package com.reclaim.backend.category;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryService {

	private final CategoryRepository categoryRepository;

	public CategoryService(CategoryRepository categoryRepository) {
		this.categoryRepository = categoryRepository;
	}

	public List<Category> findCategories() {
		return categoryRepository.findAll(Sort.by("name"));
	}

	@Transactional
	public Category createCategory(String name) {
		if (categoryRepository.existsByName(name)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That category already exists");
		}

		return categoryRepository.save(new Category(name));
	}

	@Transactional
	public Category updateCategory(Long id, String name) {
		Category category = categoryRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));

		if (!category.getName().equals(name) && categoryRepository.existsByName(name)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That category already exists");
		}

		category.setName(name);
		return categoryRepository.save(category);
	}

}
