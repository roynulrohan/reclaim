package com.reclaim.backend.founditem;

import com.reclaim.backend.category.CategoryResponse;
import com.reclaim.backend.location.LocationResponse;

import java.time.Instant;
import java.time.LocalDate;

public record FoundItemResponse(Long id, String description, LocalDate dateFound, ItemStatus status,
		CategoryResponse category, LocationResponse foundLocation, LocationResponse storageLocation,
		Instant createdAt) {

	public static FoundItemResponse from(FoundItem item) {
		return new FoundItemResponse(item.getId(), item.getDescription(), item.getDateFound(), item.getStatus(),
				CategoryResponse.from(item.getCategory()), LocationResponse.from(item.getFoundLocation()),
				LocationResponse.from(item.getStorageLocation()), item.getCreatedAt());
	}

}
