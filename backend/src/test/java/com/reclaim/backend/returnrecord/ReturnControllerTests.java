package com.reclaim.backend.returnrecord;

import com.reclaim.backend.auth.TokenService;
import com.reclaim.backend.category.Category;
import com.reclaim.backend.category.CategoryRepository;
import com.reclaim.backend.founditem.FoundItem;
import com.reclaim.backend.founditem.FoundItemRepository;
import com.reclaim.backend.founditem.ItemStatus;
import com.reclaim.backend.inquiry.Inquiry;
import com.reclaim.backend.inquiry.InquiryRepository;
import com.reclaim.backend.inquiry.InquiryStatus;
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
class ReturnControllerTests {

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

	private String adminToken;

	private String staffToken;

	private Category category;

	private Location location;

	@BeforeEach
	void createTestData() {
		User admin = userRepository.save(new User("test-admin", passwordEncoder.encode("admin-password"), Role.ADMIN));
		User staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
		adminToken = "Bearer " + tokenService.createToken(admin);
		staffToken = "Bearer " + tokenService.createToken(staff);
		category = categoryRepository.save(new Category("test-category"));
		location = locationRepository.save(new Location("test-location"));
	}

	@Test
	void returnClosesInquiryAndMarksItemReturned() {
		FoundItem item = saveItem("test-black wallet");
		Inquiry inquiry = saveInquiry("test-black wallet", item);

		assertThat(recordReturn(adminToken, inquiry, "Showed their student card")).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.isLenientlyEqualTo("""
					{
					  "itemDescription": "test-black wallet",
					  "claimantName": "Test Claimant",
					  "completedBy": "test-admin",
					  "verificationNotes": "Showed their student card"
					}
					""");

		assertThat(inquiryRepository.findById(inquiry.getId()))
			.hasValueSatisfying(saved -> assertThat(saved.getStatus()).isEqualTo(InquiryStatus.CLOSED));
		assertThat(foundItemRepository.findById(item.getId()))
			.hasValueSatisfying(saved -> assertThat(saved.getStatus()).isEqualTo(ItemStatus.RETURNED));
	}

	@Test
	void returnWithoutVerificationNotesIsRejected() {
		Inquiry inquiry = saveInquiry("test-black wallet", saveItem("test-black wallet"));

		assertThat(recordReturn(adminToken, inquiry, "")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void returnWithoutLinkedMatchIsRejected() {
		Inquiry inquiry = saveInquiry("test-black wallet", null);

		assertThat(recordReturn(adminToken, inquiry, "Showed their student card")).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void returningSameInquiryTwiceIsRejected() {
		Inquiry inquiry = saveInquiry("test-black wallet", saveItem("test-black wallet"));

		assertThat(recordReturn(adminToken, inquiry, "Showed their student card")).hasStatus(HttpStatus.CREATED);
		assertThat(recordReturn(adminToken, inquiry, "Showed their student card")).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void returnClearsLinkOnOtherOpenInquiries() {
		FoundItem item = saveItem("test-black wallet");
		Inquiry inquiry = saveInquiry("test-black wallet", item);
		Inquiry otherInquiry = saveInquiry("test-dark wallet", item);

		assertThat(recordReturn(adminToken, inquiry, "Showed their student card")).hasStatus(HttpStatus.CREATED);

		assertThat(inquiryRepository.findById(otherInquiry.getId())).hasValueSatisfying(saved -> {
			assertThat(saved.getCandidate()).isNull();
			assertThat(saved.getStatus()).isEqualTo(InquiryStatus.OPEN);
		});
	}

	@Test
	void staffCanRecordReturn() {
		Inquiry inquiry = saveInquiry("test-black wallet", saveItem("test-black wallet"));

		assertThat(recordReturn(staffToken, inquiry, "Described the keychain")).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.completedBy")
			.isEqualTo("test-staff");
	}

	private MockMvcTester.MockMvcRequestBuilder recordReturn(String token, Inquiry inquiry, String notes) {
		return mvc.post()
			.uri("/api/returns")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "inquiryId": %d, "verificationNotes": "%s" }
					""".formatted(inquiry.getId(), notes));
	}

	private FoundItem saveItem(String description) {
		return foundItemRepository
			.save(new FoundItem(description, LocalDate.of(2026, 11, 20), category, location, location));
	}

	private Inquiry saveInquiry(String description, FoundItem candidate) {
		Inquiry inquiry = new Inquiry(description, null, "Test Claimant", "test@example.com", null);
		inquiry.linkCandidate(candidate);
		return inquiryRepository.save(inquiry);
	}

}
