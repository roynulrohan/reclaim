package com.reclaim.backend.founditem;

import com.reclaim.backend.category.Category;
import com.reclaim.backend.category.CategoryRepository;
import com.reclaim.backend.location.Location;
import com.reclaim.backend.location.LocationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FoundItemService {

	private final FoundItemRepository foundItemRepository;

	private final CategoryRepository categoryRepository;

	private final LocationRepository locationRepository;

	public FoundItemService(FoundItemRepository foundItemRepository, CategoryRepository categoryRepository,
			LocationRepository locationRepository) {
		this.foundItemRepository = foundItemRepository;
		this.categoryRepository = categoryRepository;
		this.locationRepository = locationRepository;
	}

	public Page<FoundItem> searchItems(FoundItemFilter filter, Pageable pageable) {
		Specification<FoundItem> spec = Specification.unrestricted();

		if (filter.categoryId() != null) {
			spec = spec.and(FoundItemSpecifications.hasCategory(filter.categoryId()));
		}
		if (filter.locationId() != null) {
			spec = spec.and(FoundItemSpecifications.foundAt(filter.locationId()));
		}
		if (filter.dateFrom() != null) {
			spec = spec.and(FoundItemSpecifications.foundOnOrAfter(filter.dateFrom()));
		}
		if (filter.dateTo() != null) {
			spec = spec.and(FoundItemSpecifications.foundOnOrBefore(filter.dateTo()));
		}
		if (filter.description() != null && !filter.description().isBlank()) {
			spec = spec.and(FoundItemSpecifications.descriptionContains(filter.description().trim()));
		}
		if (filter.status() != null) {
			spec = spec.and(FoundItemSpecifications.hasStatus(filter.status()));
		}

		return foundItemRepository.findAll(spec, pageable);
	}

	@Transactional
	public FoundItem createItem(FoundItemRequest request) {
		FoundItem item = new FoundItem(request.description(), request.dateFound(), findCategory(request.categoryId()),
				findLocation(request.foundLocationId()), findLocation(request.storageLocationId()));
		return foundItemRepository.save(item);
	}

	@Transactional
	public FoundItem updateItem(Long id, FoundItemRequest request) {
		FoundItem item = foundItemRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Found item not found"));

		item.setDescription(request.description());
		item.setDateFound(request.dateFound());
		item.setCategory(findCategory(request.categoryId()));
		item.setFoundLocation(findLocation(request.foundLocationId()));
		item.setStorageLocation(findLocation(request.storageLocationId()));
		return foundItemRepository.save(item);
	}

	private Category findCategory(Long id) {
		return categoryRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "That category doesn't exist"));
	}

	private Location findLocation(Long id) {
		return locationRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "That location doesn't exist"));
	}

}
