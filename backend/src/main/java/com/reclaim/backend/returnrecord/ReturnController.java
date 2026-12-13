package com.reclaim.backend.returnrecord;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/returns")
public class ReturnController {

	private final ReturnService returnService;

	public ReturnController(ReturnService returnService) {
		this.returnService = returnService;
	}

	@GetMapping
	public PagedModel<ReturnResponse> listReturns(
			@PageableDefault(sort = { "returnedAt", "id" }, direction = Sort.Direction.DESC) Pageable pageable) {
		return new PagedModel<>(returnService.findReturns(pageable).map(ReturnResponse::from));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReturnResponse completeReturn(@Valid @RequestBody ReturnRequest request, @AuthenticationPrincipal Jwt jwt) {
		return ReturnResponse.from(returnService.completeReturn(request, Long.valueOf(jwt.getSubject())));
	}

}
