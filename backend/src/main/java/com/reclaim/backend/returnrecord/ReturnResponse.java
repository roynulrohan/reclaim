package com.reclaim.backend.returnrecord;

import java.time.Instant;

public record ReturnResponse(Long id, Long itemId, String itemDescription, Long inquiryId, String claimantName,
		String completedBy, String verificationNotes, Instant returnedAt) {

	public static ReturnResponse from(ReturnRecord returnRecord) {
		return new ReturnResponse(returnRecord.getId(), returnRecord.getItem().getId(),
				returnRecord.getItem().getDescription(), returnRecord.getInquiry().getId(),
				returnRecord.getInquiry().getClaimantName(), returnRecord.getCompletedBy().getUsername(),
				returnRecord.getVerificationNotes(), returnRecord.getReturnedAt());
	}

}
