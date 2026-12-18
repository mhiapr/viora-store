package ir.platform.admin.contracts.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminOrderStatusRequest(@NotBlank String status) {
}
