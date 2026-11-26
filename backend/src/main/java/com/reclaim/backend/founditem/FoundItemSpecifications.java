package com.reclaim.backend.founditem;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class FoundItemSpecifications {

	public static Specification<FoundItem> hasCategory(Long categoryId) {
		return (root, query, builder) -> builder.equal(root.get("category").get("id"), categoryId);
	}

	public static Specification<FoundItem> foundAt(Long locationId) {
		return (root, query, builder) -> builder.equal(root.get("foundLocation").get("id"), locationId);
	}

	public static Specification<FoundItem> foundOnOrAfter(LocalDate date) {
		return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get("dateFound"), date);
	}

	public static Specification<FoundItem> foundOnOrBefore(LocalDate date) {
		return (root, query, builder) -> builder.lessThanOrEqualTo(root.get("dateFound"), date);
	}

	public static Specification<FoundItem> descriptionContains(String text) {
		return (root, query, builder) -> builder.like(builder.lower(root.get("description")),
				"%" + text.toLowerCase() + "%");
	}

	public static Specification<FoundItem> hasStatus(ItemStatus status) {
		return (root, query, builder) -> builder.equal(root.get("status"), status);
	}

}
