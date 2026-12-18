package ir.platform.admin.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminReviewStatusRequest(@NotBlank String status) {
}
