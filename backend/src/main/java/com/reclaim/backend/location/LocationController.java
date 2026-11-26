package com.reclaim.backend.location;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

	private final LocationService locationService;

	public LocationController(LocationService locationService) {
		this.locationService = locationService;
	}

	@GetMapping
	public List<LocationResponse> listLocations() {
		return locationService.findLocations().stream().map(LocationResponse::from).toList();
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public LocationResponse createLocation(@Valid @RequestBody LocationRequest request) {
		return LocationResponse.from(locationService.createLocation(request.name()));
	}

	@PutMapping("/{id}")
	public LocationResponse updateLocation(@PathVariable Long id, @Valid @RequestBody LocationRequest request) {
		return LocationResponse.from(locationService.updateLocation(id, request.name()));
	}

}
