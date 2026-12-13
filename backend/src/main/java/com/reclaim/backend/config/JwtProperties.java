package com.reclaim.backend.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

// HS256 needs a key of at least 256 bits, so the secret must be 32 characters or more
@ConfigurationProperties("app.jwt")
@Validated
public record JwtProperties(@NotBlank @Size(min = 32, message = "must be at least 32 characters long") String secret,
		Duration expiry) {
}
