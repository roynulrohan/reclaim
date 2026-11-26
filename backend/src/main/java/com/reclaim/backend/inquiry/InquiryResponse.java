package com.reclaim.backend.inquiry;

import com.reclaim.backend.founditem.FoundItemResponse;

import java.time.Instant;
import java.time.LocalDate;

public record InquiryResponse(Long id, String itemDescription, LocalDate dateLost, String claimantName,
		String claimantContact, String notes, InquiryStatus status, FoundItemResponse candidate, Instant createdAt) {

	public static InquiryResponse from(Inquiry inquiry) {
		FoundItemResponse candidate = inquiry.getCandidate() == null ? null
				: FoundItemResponse.from(inquiry.getCandidate());
		return new InquiryResponse(inquiry.getId(), inquiry.getItemDescription(), inquiry.getDateLost(),
				inquiry.getClaimantName(), inquiry.getClaimantContact(), inquiry.getNotes(), inquiry.getStatus(),
				candidate, inquiry.getCreatedAt());
	}

}
