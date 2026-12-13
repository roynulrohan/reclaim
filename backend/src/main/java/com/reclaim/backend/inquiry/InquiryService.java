package com.reclaim.backend.inquiry;

import com.reclaim.backend.founditem.FoundItem;
import com.reclaim.backend.founditem.FoundItemRepository;
import com.reclaim.backend.founditem.ItemStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InquiryService {

	private final InquiryRepository inquiryRepository;

	private final FoundItemRepository foundItemRepository;

	public InquiryService(InquiryRepository inquiryRepository, FoundItemRepository foundItemRepository) {
		this.inquiryRepository = inquiryRepository;
		this.foundItemRepository = foundItemRepository;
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

	@Transactional
	public Inquiry linkCandidate(Long inquiryId, Long itemId) {
		Inquiry inquiry = findInquiry(inquiryId);
		FoundItem item = foundItemRepository.findById(itemId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Found item not found"));

		if (inquiry.getStatus() == InquiryStatus.CLOSED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This inquiry is closed");
		}
		if (item.getStatus() != ItemStatus.IN_STORAGE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This item has already been returned");
		}

		inquiry.linkCandidate(item);
		return inquiryRepository.save(inquiry);
	}

	@Transactional
	public Inquiry clearCandidate(Long inquiryId, String note) {
		Inquiry inquiry = findInquiry(inquiryId);

		if (inquiry.getStatus() == InquiryStatus.CLOSED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This inquiry is closed");
		}

		inquiry.clearCandidate(note);
		return inquiryRepository.save(inquiry);
	}

	private Inquiry findInquiry(Long id) {
		return inquiryRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inquiry not found"));
	}

}
