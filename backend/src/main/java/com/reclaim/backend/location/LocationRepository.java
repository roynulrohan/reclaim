package com.reclaim.backend.location;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationRepository extends JpaRepository<Location, Long> {

	boolean existsByName(String name);

}
