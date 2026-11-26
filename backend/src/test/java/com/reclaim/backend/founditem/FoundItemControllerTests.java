package com.reclaim.backend.founditem;

import com.reclaim.backend.auth.TokenService;
import com.reclaim.backend.category.Category;
import com.reclaim.backend.category.CategoryRepository;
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
class FoundItemControllerTests {

	@Autowired
	private MockMvcTester mvc;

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

	private Location storageRoom;

	@BeforeEach
	void createTestData() {
		User staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
		token = "Bearer " + tokenService.createToken(staff);
		category = categoryRepository.save(new Category("test-category"));
		location = locationRepository.save(new Location("test-location"));
		storageRoom = locationRepository.save(new Location("test-storage-room"));
	}

	@Test
	void newItemIsSavedInStorage() {
		assertThat(mvc.post()
			.uri("/api/found-items")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "description": "test-black wallet",
					  "dateFound": "2026-11-20",
					  "categoryId": %d,
					  "foundLocationId": %d,
					  "storageLocationId": %d
					}
					""".formatted(category.getId(), location.getId(), storageRoom.getId())))
			.hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.status")
			.isEqualTo("IN_STORAGE");
	}

	@Test
	void missingDetailsAreRejected() {
		assertThat(mvc.post()
			.uri("/api/found-items")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "description": "",
					  "categoryId": %d,
					  "foundLocationId": %d,
					  "storageLocationId": %d
					}
					""".formatted(category.getId(), location.getId(), storageRoom.getId())))
			.hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void staffCanUpdateItem() {
		FoundItem item = foundItemRepository
			.save(new FoundItem("test-black wallet", LocalDate.of(2026, 11, 20), category, location, location));

		assertThat(mvc.put()
			.uri("/api/found-items/{id}", item.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					  "description": "test-black leather wallet",
					  "dateFound": "2026-11-20",
					  "categoryId": %d,
					  "foundLocationId": %d,
					  "storageLocationId": %d
					}
					""".formatted(category.getId(), location.getId(), storageRoom.getId()))).hasStatusOk()
			.bodyJson()
			.extractingPath("$.storageLocation.name")
			.isEqualTo("test-storage-room");
	}

}
