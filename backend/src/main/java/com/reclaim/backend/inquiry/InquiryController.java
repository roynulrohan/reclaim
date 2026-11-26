package com.reclaim.backend.inquiry;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {

	private final InquiryService inquiryService;

	public InquiryController(InquiryService inquiryService) {
		this.inquiryService = inquiryService;
	}

	@GetMapping
	public PagedModel<InquiryResponse> searchInquiries(@RequestParam(required = false) InquiryStatus status,
			@PageableDefault(sort = { "createdAt", "id" }, direction = Sort.Direction.DESC) Pageable pageable) {
		return new PagedModel<>(inquiryService.searchInquiries(status, pageable).map(InquiryResponse::from));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public InquiryResponse createInquiry(@Valid @RequestBody InquiryRequest request) {
		return InquiryResponse.from(inquiryService.createInquiry(request));
	}

	@PutMapping("/{id}")
	public InquiryResponse updateInquiry(@PathVariable Long id, @Valid @RequestBody InquiryRequest request) {
		return InquiryResponse.from(inquiryService.updateInquiry(id, request));
	}

	@PostMapping("/{id}/link")
	public InquiryResponse linkCandidate(@PathVariable Long id, @Valid @RequestBody LinkCandidateRequest request) {
		return InquiryResponse.from(inquiryService.linkCandidate(id, request.itemId()));
	}

	@PostMapping("/{id}/clear")
	public InquiryResponse clearCandidate(@PathVariable Long id, @Valid @RequestBody ClearCandidateRequest request) {
		return InquiryResponse.from(inquiryService.clearCandidate(id, request.note()));
	}

}
