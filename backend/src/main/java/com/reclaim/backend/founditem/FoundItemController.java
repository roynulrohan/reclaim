package com.reclaim.backend.founditem;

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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/found-items")
public class FoundItemController {

	private final FoundItemService foundItemService;

	public FoundItemController(FoundItemService foundItemService) {
		this.foundItemService = foundItemService;
	}

	@GetMapping
	public PagedModel<FoundItemResponse> searchItems(FoundItemFilter filter,
			@PageableDefault(sort = { "dateFound", "id" }, direction = Sort.Direction.DESC) Pageable pageable) {
		return new PagedModel<>(foundItemService.searchItems(filter, pageable).map(FoundItemResponse::from));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public FoundItemResponse createItem(@Valid @RequestBody FoundItemRequest request) {
		return FoundItemResponse.from(foundItemService.createItem(request));
	}

	@PutMapping("/{id}")
	public FoundItemResponse updateItem(@PathVariable Long id, @Valid @RequestBody FoundItemRequest request) {
		return FoundItemResponse.from(foundItemService.updateItem(id, request));
	}

}
