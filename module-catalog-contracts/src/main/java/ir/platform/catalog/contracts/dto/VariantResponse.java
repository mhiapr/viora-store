package ir.platform.catalog.contracts.dto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

public record VariantResponse(
        UUID id,
        String sku,
        Map<String, String> attributes,
        BigDecimal basePriceAmount,
        String basePriceCurrency,
        boolean active
) {
}
