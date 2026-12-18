package ir.platform.vendor.contracts.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateVendorRequest(
        @NotBlank @Size(max = 300) String businessName,
        @NotBlank @Size(max = 50) String nationalId,
        @DecimalMin("0.00") @DecimalMax("100.00") BigDecimal defaultCommissionRate
) {
}
