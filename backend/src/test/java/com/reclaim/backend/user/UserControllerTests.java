package com.reclaim.backend.user;

import com.reclaim.backend.auth.TokenService;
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
class UserControllerTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private User admin;

	private User staff;

	@BeforeEach
	void createTestUsers() {
		admin = userRepository.save(new User("test-admin", passwordEncoder.encode("admin-password"), Role.ADMIN));
		staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
	}

	private String bearer(User user) {
		return "Bearer " + tokenService.createToken(user);
	}

	@Test
	void adminCanListAccounts() {
		assertThat(mvc.get().uri("/api/users").header(HttpHeaders.AUTHORIZATION, bearer(admin))).hasStatusOk()
			.bodyJson()
			.extractingPath("$.content")
			.asArray()
			.isNotEmpty();
	}

	@Test
	void adminCanCreateAccount() {
		assertThat(mvc.post()
			.uri("/api/users")
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "username": "test-new-staff", "password": "new-password", "role": "STAFF" }
					""")).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.username")
			.isEqualTo("test-new-staff");
	}

	@Test
	void adminCanUpdateAccount() {
		assertThat(mvc.put()
			.uri("/api/users/{id}", staff.getId())
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "username": "test-staff", "role": "ADMIN" }
					""")).hasStatusOk().bodyJson().extractingPath("$.role").isEqualTo("ADMIN");
	}

	@Test
	void adminCanDisableAccount() {
		assertThat(mvc.post()
			.uri("/api/users/{id}/disable", staff.getId())
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))).hasStatus(HttpStatus.NO_CONTENT);

		assertThat(userRepository.findById(staff.getId()))
			.hasValueSatisfying(user -> assertThat(user.isEnabled()).isFalse());
	}

	@Test
	void adminCanEnableDisabledAccount() {
		staff.disable();
		userRepository.save(staff);

		assertThat(mvc.post()
			.uri("/api/users/{id}/enable", staff.getId())
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))).hasStatus(HttpStatus.NO_CONTENT);

		assertThat(mvc.post().uri("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
				{ "username": "test-staff", "password": "staff-password" }
				""")).hasStatusOk();
	}

	@Test
	void staffCannotEnableAccount() {
		assertThat(mvc.post()
			.uri("/api/users/{id}/enable", staff.getId())
			.header(HttpHeaders.AUTHORIZATION, bearer(staff))).hasStatus(HttpStatus.FORBIDDEN);
	}

	@Test
	void staffCannotManageAccounts() {
		assertThat(mvc.get().uri("/api/users").header(HttpHeaders.AUTHORIZATION, bearer(staff)))
			.hasStatus(HttpStatus.FORBIDDEN);

		assertThat(mvc.post()
			.uri("/api/users")
			.header(HttpHeaders.AUTHORIZATION, bearer(staff))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "username": "test-new-admin", "password": "new-password", "role": "ADMIN" }
					""")).hasStatus(HttpStatus.FORBIDDEN);
	}

	@Test
	void disabledAdminTokenIsRejected() {
		String token = bearer(admin);
		admin.disable();
		userRepository.saveAndFlush(admin);

		assertThat(mvc.get().uri("/api/users").header(HttpHeaders.AUTHORIZATION, token))
			.hasStatus(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void duplicateUsernameIsRejected() {
		assertThat(mvc.post()
			.uri("/api/users")
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "username": "test-staff", "password": "new-password", "role": "STAFF" }
					""")).hasStatus(HttpStatus.CONFLICT);
	}

	@Test
	void shortPasswordIsRejected() {
		assertThat(mvc.post()
			.uri("/api/users")
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "username": "test-new-staff", "password": "short", "role": "STAFF" }
					""")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void adminCannotDisableOwnAccount() {
		assertThat(mvc.post()
			.uri("/api/users/{id}/disable", admin.getId())
			.header(HttpHeaders.AUTHORIZATION, bearer(admin))).hasStatus(HttpStatus.BAD_REQUEST);
	}

}
