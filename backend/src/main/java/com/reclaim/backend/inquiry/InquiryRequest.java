package com.reclaim.backend.inquiry;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InquiryRequest(@NotBlank String itemDescription, @PastOrPresent LocalDate dateLost,
		@NotBlank @Size(max = 100) String claimantName, @NotBlank @Size(max = 255) String claimantContact,
		String notes) {
}
