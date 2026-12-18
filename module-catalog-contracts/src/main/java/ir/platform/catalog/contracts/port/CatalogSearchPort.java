package ir.platform.catalog.contracts.port;

import ir.platform.catalog.contracts.dto.ProductSummary;

import java.util.List;
import java.util.UUID;

public interface CatalogSearchPort {

    List<ProductSummary> search(String query, UUID categoryId, UUID brandId, int page, int size);

    long count(String query, UUID categoryId, UUID brandId);
}
