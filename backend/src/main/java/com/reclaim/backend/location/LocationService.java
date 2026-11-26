package com.reclaim.backend.location;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LocationService {

	private final LocationRepository locationRepository;

	public LocationService(LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	public List<Location> findLocations() {
		return locationRepository.findAll(Sort.by("name"));
	}

	@Transactional
	public Location createLocation(String name) {
		if (locationRepository.existsByName(name)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That location already exists");
		}

		return locationRepository.save(new Location(name));
	}

	@Transactional
	public Location updateLocation(Long id, String name) {
		Location location = locationRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));

		if (!location.getName().equals(name) && locationRepository.existsByName(name)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "That location already exists");
		}

		location.setName(name);
		return locationRepository.save(location);
	}

}
