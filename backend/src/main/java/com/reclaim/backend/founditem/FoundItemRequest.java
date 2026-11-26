package com.reclaim.backend.founditem;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record FoundItemRequest(@NotBlank String description, @NotNull @PastOrPresent LocalDate dateFound,
		@NotNull Long categoryId, @NotNull Long foundLocationId, @NotNull Long storageLocationId) {
}
