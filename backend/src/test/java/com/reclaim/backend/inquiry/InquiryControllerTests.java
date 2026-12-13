package com.reclaim.backend.inquiry;

import com.reclaim.backend.auth.TokenService;
import com.reclaim.backend.category.Category;
import com.reclaim.backend.category.CategoryRepository;
import com.reclaim.backend.founditem.FoundItem;
import com.reclaim.backend.founditem.FoundItemRepository;
import com.reclaim.backend.founditem.ItemStatus;
import com.reclaim.backend.location.Location;
import com.reclaim.backend.location.LocationRepository;
import com.reclaim.backend.user.Role;
import com.reclaim.backend.user.User;
import com.reclaim.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InquiryControllerTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private InquiryRepository inquiryRepository;

	@Autowired
	private FoundItemRepository foundItemRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private String token;

	private Category category;

	private Location location;

	@BeforeEach
	void createTestData() {
		User staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
		token = "Bearer " + tokenService.createToken(staff);
		category = categoryRepository.save(new Category("test-category"));
		location = locationRepository.save(new Location("test-location"));
	}

	@Test
	void newInquiryStartsOpen() {
		assertThat(mvc.post()
			.uri("/api/inquiries")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "itemDescription": "test-black wallet",
					  "dateLost": "2026-11-20",
					  "claimantName": "Test Claimant",
					  "claimantContact": "test@example.com"
					}
					""")).hasStatus(HttpStatus.CREATED).bodyJson().extractingPath("$.status").isEqualTo("OPEN");
	}

	@Test
	void missingDetailsAreRejected() {
		assertThat(mvc.post()
			.uri("/api/inquiries")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "itemDescription": "test-black wallet",
					  "claimantName": "",
					  "claimantContact": "test@example.com"
					}
					""")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void staffCanUpdateInquiry() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));

		assertThat(mvc.put()
			.uri("/api/inquiries/{id}", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "itemDescription": "test-black wallet",
					  "dateLost": "2026-11-20",
					  "claimantName": "Test Claimant",
					  "claimantContact": "test@example.com",
					  "notes": "Has a library card inside"
					}
					""")).hasStatusOk().bodyJson().extractingPath("$.notes").isEqualTo("Has a library card inside");
	}

	@Test
	void listFiltersByStatus() {
		Inquiry closed = inquiryRepository
			.save(new Inquiry("test-phone", LocalDate.of(2026, 11, 1), "Test Claimant", "test@example.com", null));
		inquiryRepository
			.save(new Inquiry("test-scarf", LocalDate.of(2026, 11, 1), "Test Claimant", "test@example.com", null));
		closed.close();
		inquiryRepository.save(closed);

		assertThat(mvc.get().uri("/api/inquiries").param("status", "CLOSED").header(HttpHeaders.AUTHORIZATION, token))
			.hasStatusOk()
			.bodyJson()
			.extractingPath("$.content[*].itemDescription")
			.asArray()
			.contains("test-phone")
			.doesNotContain("test-scarf");
	}

	@Test
	void linkingSetsCandidateWithoutChangingStatus() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));
		FoundItem item = saveItem("test-black wallet");

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/link", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "itemId": %d }
					""".formatted(item.getId()))).hasStatusOk()
			.bodyJson()
			.extractingPath("$.candidate.description")
			.isEqualTo("test-black wallet");

		assertThat(inquiryRepository.findById(inquiry.getId())).hasValueSatisfying(saved -> {
			assertThat(saved.getStatus()).isEqualTo(InquiryStatus.OPEN);
			assertThat(saved.getCandidate().getStatus()).isEqualTo(ItemStatus.IN_STORAGE);
		});
	}

	@Test
	void linkingAnotherItemReplacesCandidate() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));
		inquiry.linkCandidate(saveItem("test-brown wallet"));
		inquiryRepository.save(inquiry);
		FoundItem otherItem = saveItem("test-black wallet");

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/link", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "itemId": %d }
					""".formatted(otherItem.getId()))).hasStatusOk()
			.bodyJson()
			.extractingPath("$.candidate.description")
			.isEqualTo("test-black wallet");
	}

	@Test
	void clearingRemovesCandidateAndKeepsNote() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", "Called the claimant"));
		FoundItem item = saveItem("test-brown wallet");
		inquiry.linkCandidate(item);
		inquiryRepository.save(inquiry);

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/clear", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "note": "Their wallet is black, not brown" }
					""")).hasStatusOk();

		assertThat(inquiryRepository.findById(inquiry.getId())).hasValueSatisfying(saved -> {
			assertThat(saved.getCandidate()).isNull();
			assertThat(saved.getNotes()).isEqualTo("Called the claimant\nTheir wallet is black, not brown");
			assertThat(saved.getStatus()).isEqualTo(InquiryStatus.OPEN);
		});
		assertThat(foundItemRepository.findById(item.getId()))
			.hasValueSatisfying(saved -> assertThat(saved.getStatus()).isEqualTo(ItemStatus.IN_STORAGE));
	}

	@Test
	void linkingReturnedItemIsRejected() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));
		FoundItem item = saveItem("test-black wallet");
		item.markReturned();
		foundItemRepository.save(item);

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/link", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "itemId": %d }
					""".formatted(item.getId()))).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void linkingToClosedInquiryIsRejected() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));
		inquiry.close();
		inquiryRepository.save(inquiry);
		FoundItem item = saveItem("test-black wallet");

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/link", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "itemId": %d }
					""".formatted(item.getId()))).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void clearingClosedInquiryIsRejected() {
		Inquiry inquiry = inquiryRepository
			.save(new Inquiry("test-black wallet", null, "Test Claimant", "test@example.com", null));
		inquiry.linkCandidate(saveItem("test-black wallet"));
		inquiry.close();
		inquiryRepository.save(inquiry);

		assertThat(mvc.post()
			.uri("/api/inquiries/{id}/clear", inquiry.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "note": "" }
					""")).hasStatus(HttpStatus.CONFLICT);
	}

	private FoundItem saveItem(String description) {
		return foundItemRepository
			.save(new FoundItem(description, LocalDate.of(2026, 11, 20), category, location, location));
	}

}
