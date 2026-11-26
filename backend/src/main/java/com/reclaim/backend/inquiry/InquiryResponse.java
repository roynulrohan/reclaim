package com.reclaim.backend.inquiry;

import java.time.Instant;
import java.time.LocalDate;

public record InquiryResponse(Long id, String itemDescription, LocalDate dateLost, String claimantName,
		String claimantContact, String notes, InquiryStatus status, Instant createdAt) {

	public static InquiryResponse from(Inquiry inquiry) {
		return new InquiryResponse(inquiry.getId(), inquiry.getItemDescription(), inquiry.getDateLost(),
				inquiry.getClaimantName(), inquiry.getClaimantContact(), inquiry.getNotes(), inquiry.getStatus(),
				inquiry.getCreatedAt());
	}

}
