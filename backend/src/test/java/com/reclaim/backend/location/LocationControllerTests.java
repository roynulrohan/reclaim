package com.reclaim.backend.location;

import com.reclaim.backend.auth.TokenService;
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

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LocationControllerTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private String token;

	private Location location;

	@BeforeEach
	void createTestData() {
		User staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
		token = "Bearer " + tokenService.createToken(staff);
		location = locationRepository.save(new Location("test-location"));
	}

	@Test
	void staffCanListLocations() {
		assertThat(mvc.get().uri("/api/locations").header(HttpHeaders.AUTHORIZATION, token)).hasStatusOk()
			.bodyJson()
			.extractingPath("$[*].name")
			.asArray()
			.contains("test-location");
	}

	@Test
	void staffCanCreateLocation() {
		assertThat(mvc.post()
			.uri("/api/locations")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-new-location" }
					""")).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.name")
			.isEqualTo("test-new-location");
	}

	@Test
	void staffCanRenameLocation() {
		assertThat(mvc.put()
			.uri("/api/locations/{id}", location.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-renamed-location" }
					""")).hasStatusOk().bodyJson().extractingPath("$.name").isEqualTo("test-renamed-location");
	}

	@Test
	void duplicateLocationNameIsRejected() {
		assertThat(mvc.post()
			.uri("/api/locations")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-location" }
					""")).hasStatus(HttpStatus.CONFLICT);
	}

}
