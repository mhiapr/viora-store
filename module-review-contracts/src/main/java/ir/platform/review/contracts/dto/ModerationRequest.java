package ir.platform.review.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record ModerationRequest(@NotBlank String status) {
}
