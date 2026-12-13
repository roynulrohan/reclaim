package com.reclaim.backend.inquiry;

import com.reclaim.backend.founditem.FoundItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {

	Page<Inquiry> findByStatus(InquiryStatus status, Pageable pageable);

	List<Inquiry> findByCandidateAndStatus(FoundItem candidate, InquiryStatus status);

}
