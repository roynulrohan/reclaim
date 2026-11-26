package com.reclaim.backend.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Leave out the password to keep the current one
public record UpdateUserRequest(@NotBlank @Size(max = 50) String username, @NotNull Role role,
		@Size(min = 8, max = 72) String password) {
}
