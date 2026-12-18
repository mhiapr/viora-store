package ir.platform.inventory.contracts.dto;

import java.util.UUID;

public record WarehouseResponse(
        UUID id,
        String name,
        String city,
        String address,
        boolean active
) {
}
