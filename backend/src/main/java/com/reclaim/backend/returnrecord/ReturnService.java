package com.reclaim.backend.returnrecord;

import com.reclaim.backend.founditem.FoundItem;
import com.reclaim.backend.founditem.ItemStatus;
import com.reclaim.backend.inquiry.Inquiry;
import com.reclaim.backend.inquiry.InquiryRepository;
import com.reclaim.backend.inquiry.InquiryStatus;
import com.reclaim.backend.user.User;
import com.reclaim.backend.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReturnService {

	private final ReturnRecordRepository returnRecordRepository;

	private final InquiryRepository inquiryRepository;

	private final UserRepository userRepository;

	public ReturnService(ReturnRecordRepository returnRecordRepository, InquiryRepository inquiryRepository,
			UserRepository userRepository) {
		this.returnRecordRepository = returnRecordRepository;
		this.inquiryRepository = inquiryRepository;
		this.userRepository = userRepository;
	}

	public Page<ReturnRecord> findReturns(Pageable pageable) {
		return returnRecordRepository.findAll(pageable);
	}

	@Transactional
	public ReturnRecord completeReturn(ReturnRequest request, Long staffId) {
		Inquiry inquiry = inquiryRepository.findById(request.inquiryId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inquiry not found"));

		if (inquiry.getStatus() == InquiryStatus.CLOSED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This inquiry is already closed");
		}
		if (inquiry.getCandidate() == null) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Link a possible match before recording a return");
		}

		FoundItem item = inquiry.getCandidate();
		if (item.getStatus() != ItemStatus.IN_STORAGE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "This item has already been returned");
		}

		User staff = userRepository.findById(staffId).orElseThrow();
		ReturnRecord returnRecord = returnRecordRepository
			.save(new ReturnRecord(item, inquiry, staff, request.verificationNotes()));

		item.markReturned();
		inquiry.close();

		// Other open inquiries that pointed at this item lose the link but stay open
		for (Inquiry other : inquiryRepository.findByCandidateAndStatus(item, InquiryStatus.OPEN)) {
			if (!other.getId().equals(inquiry.getId())) {
				other.clearCandidate(null);
			}
		}

		return returnRecord;
	}

}
