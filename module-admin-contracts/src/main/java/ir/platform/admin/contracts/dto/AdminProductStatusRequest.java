package ir.platform.admin.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminProductStatusRequest(@NotBlank String status) {
}
