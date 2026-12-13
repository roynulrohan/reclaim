package com.reclaim.backend.returnrecord;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReturnRequest(@NotNull Long inquiryId, @NotBlank String verificationNotes) {
}
