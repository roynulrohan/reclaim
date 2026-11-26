package com.reclaim.backend.founditem;

import com.reclaim.backend.category.Category;
import com.reclaim.backend.location.Location;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "found_items")
public class FoundItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String description;

	@Column(nullable = false)
	private LocalDate dateFound;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ItemStatus status = ItemStatus.IN_STORAGE;

	@ManyToOne(optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	@ManyToOne(optional = false)
	@JoinColumn(name = "found_location_id")
	private Location foundLocation;

	@ManyToOne(optional = false)
	@JoinColumn(name = "storage_location_id")
	private Location storageLocation;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	protected FoundItem() {
	}

	public FoundItem(String description, LocalDate dateFound, Category category, Location foundLocation,
			Location storageLocation) {
		this.description = description;
		this.dateFound = dateFound;
		this.category = category;
		this.foundLocation = foundLocation;
		this.storageLocation = storageLocation;
	}

	public Long getId() {
		return id;
	}

	public String getDescription() {
		return description;
	}

	public LocalDate getDateFound() {
		return dateFound;
	}

	public ItemStatus getStatus() {
		return status;
	}

	public Category getCategory() {
		return category;
	}

	public Location getFoundLocation() {
		return foundLocation;
	}

	public Location getStorageLocation() {
		return storageLocation;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setDateFound(LocalDate dateFound) {
		this.dateFound = dateFound;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public void setFoundLocation(Location foundLocation) {
		this.foundLocation = foundLocation;
	}

	public void setStorageLocation(Location storageLocation) {
		this.storageLocation = storageLocation;
	}

	public void markReturned() {
		this.status = ItemStatus.RETURNED;
	}

}
