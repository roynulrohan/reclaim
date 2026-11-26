package com.reclaim.backend.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LocationRequest(@NotBlank @Size(max = 100) String name) {
}
