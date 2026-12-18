package ir.platform.search.application;

import ir.platform.catalog.contracts.port.CatalogSearchPort;
import ir.platform.search.contracts.dto.SearchResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SearchService {

    private static final int MAX_PAGE_SIZE = 100;

    private final CatalogSearchPort catalogSearch;

    public SearchService(CatalogSearchPort catalogSearch) {
        this.catalogSearch = catalogSearch;
    }

    @Transactional(readOnly = true)
    public SearchResponse searchProducts(String query, UUID categoryId, UUID brandId, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return new SearchResponse(
                catalogSearch.search(query, categoryId, brandId, safePage, safeSize),
                safePage,
                safeSize,
                catalogSearch.count(query, categoryId, brandId));
    }
}
