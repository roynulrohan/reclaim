package com.reclaim.backend.category;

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
class CategoryControllerTests {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	private String token;

	private Category category;

	@BeforeEach
	void createTestData() {
		User staff = userRepository.save(new User("test-staff", passwordEncoder.encode("staff-password"), Role.STAFF));
		token = "Bearer " + tokenService.createToken(staff);
		category = categoryRepository.save(new Category("test-category"));
	}

	@Test
	void staffCanListCategories() {
		assertThat(mvc.get().uri("/api/categories").header(HttpHeaders.AUTHORIZATION, token)).hasStatusOk()
			.bodyJson()
			.extractingPath("$[*].name")
			.asArray()
			.contains("test-category");
	}

	@Test
	void staffCanCreateCategory() {
		assertThat(mvc.post()
			.uri("/api/categories")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-new-category" }
					""")).hasStatus(HttpStatus.CREATED)
			.bodyJson()
			.extractingPath("$.name")
			.isEqualTo("test-new-category");
	}

	@Test
	void staffCanRenameCategory() {
		assertThat(mvc.put()
			.uri("/api/categories/{id}", category.getId())
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-renamed-category" }
					""")).hasStatusOk().bodyJson().extractingPath("$.name").isEqualTo("test-renamed-category");
	}

	@Test
	void duplicateCategoryNameIsRejected() {
		assertThat(mvc.post()
			.uri("/api/categories")
			.header(HttpHeaders.AUTHORIZATION, token)
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{ "name": "test-category" }
					""")).hasStatus(HttpStatus.CONFLICT);
	}

}
