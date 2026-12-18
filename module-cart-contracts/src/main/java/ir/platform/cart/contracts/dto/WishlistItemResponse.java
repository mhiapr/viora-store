package ir.platform.cart.contracts.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WishlistItemResponse(UUID id, String sku, OffsetDateTime addedAt) {
}
