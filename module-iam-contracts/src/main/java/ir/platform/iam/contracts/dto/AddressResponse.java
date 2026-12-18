package ir.platform.iam.contracts.dto;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String recipientName,
        String recipientPhone,
        String province,
        String city,
        String postalCode,
        String fullAddress,
        boolean defaultAddress
) {
}
