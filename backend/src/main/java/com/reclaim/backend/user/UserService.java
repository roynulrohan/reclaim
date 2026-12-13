package com.reclaim.backend.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public Page<User> findUsers(Pageable pageable) {
		return userRepository.findAll(pageable);
	}

	@Transactional
	public User createUser(CreateUserRequest request) {
		if (userRepository.existsByUsername(request.username())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already taken");
		}

		return userRepository
			.save(new User(request.username(), passwordEncoder.encode(request.password()), request.role()));
	}

	@Transactional
	public User updateUser(Long id, UpdateUserRequest request, Long currentUserId) {
		User user = findUser(id);

		// Otherwise the last admin could lock themselves out
		if (user.getId().equals(currentUserId) && request.role() != user.getRole()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't change your own role");
		}
		if (!user.getUsername().equals(request.username()) && userRepository.existsByUsername(request.username())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already taken");
		}

		user.setUsername(request.username());
		user.setRole(request.role());
		if (request.password() != null) {
			user.setPasswordHash(passwordEncoder.encode(request.password()));
		}
		return userRepository.save(user);
	}

	@Transactional
	public void disableUser(Long id, Long currentUserId) {
		User user = findUser(id);

		if (user.getId().equals(currentUserId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't disable your own account");
		}

		user.disable();
		userRepository.save(user);
	}

	@Transactional
	public void enableUser(Long id) {
		User user = findUser(id);

		user.enable();
		userRepository.save(user);
	}

	private User findUser(Long id) {
		return userRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
	}

}
