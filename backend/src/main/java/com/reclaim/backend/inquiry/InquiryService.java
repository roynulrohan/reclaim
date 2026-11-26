package com.reclaim.backend.inquiry;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InquiryService {

	private final InquiryRepository inquiryRepository;

	public InquiryService(InquiryRepository inquiryRepository) {
		this.inquiryRepository = inquiryRepository;
	}

	public Page<Inquiry> searchInquiries(InquiryStatus status, Pageable pageable) {
		if (status == null) {
			return inquiryRepository.findAll(pageable);
		}
		return inquiryRepository.findByStatus(status, pageable);
	}

	@Transactional
	public Inquiry createInquiry(InquiryRequest request) {
		Inquiry inquiry = new Inquiry(request.itemDescription(), request.dateLost(), request.claimantName(),
				request.claimantContact(), request.notes());
		return inquiryRepository.save(inquiry);
	}

	@Transactional
	public Inquiry updateInquiry(Long id, InquiryRequest request) {
		Inquiry inquiry = findInquiry(id);

		inquiry.setItemDescription(request.itemDescription());
		inquiry.setDateLost(request.dateLost());
		inquiry.setClaimantName(request.claimantName());
		inquiry.setClaimantContact(request.claimantContact());
		inquiry.setNotes(request.notes());
		return inquiryRepository.save(inquiry);
	}

	private Inquiry findInquiry(Long id) {
		return inquiryRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inquiry not found"));
	}

}
