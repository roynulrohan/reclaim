package com.reclaim.backend.founditem;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record FoundItemFilter(Long categoryId, Long locationId,
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo, String description, ItemStatus status) {
}
