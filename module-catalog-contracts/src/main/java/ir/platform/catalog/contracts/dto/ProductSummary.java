package ir.platform.catalog.contracts.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductSummary(
        UUID id,
        String title,
        String slug,
        String status,
        UUID categoryId,
        UUID brandId,
        String primaryImageUrl,
        BigDecimal minPriceAmount,
        String currency
) {
}
