package com.reclaim.backend.inquiry;

import jakarta.validation.constraints.NotNull;

public record LinkCandidateRequest(@NotNull Long itemId) {
}
