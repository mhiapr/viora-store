package ir.platform.catalog.infrastructure;

import ir.platform.catalog.application.CatalogMapper;
import ir.platform.catalog.application.ProductTextSearch;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.catalog.contracts.port.CatalogSearchPort;
import ir.platform.catalog.domain.model.Product;
import ir.platform.catalog.infrastructure.persistence.ProductImageJpaRepository;
import ir.platform.catalog.infrastructure.persistence.ProductJpaRepository;
import ir.platform.catalog.infrastructure.persistence.VariantJpaRepository;
import ir.platform.shared.kernel.text.PersianTextNormalizer;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
public class CatalogSearchAdapter implements CatalogSearchPort {

    private final ProductJpaRepository products;
    private final VariantJpaRepository variants;
    private final ProductImageJpaRepository images;

    public CatalogSearchAdapter(ProductJpaRepository products,
                                VariantJpaRepository variants,
                                ProductImageJpaRepository images) {
        this.products = products;
        this.variants = variants;
        this.images = images;
    }

    @Override
    public List<ProductSummary> search(String query, UUID categoryId, UUID brandId, int page, int size) {
        List<String> tokens = ProductTextSearch.tokenize(query);
        if (tokens.isEmpty()) {
            String normalized = normalizeQuery(query);
            return products.searchPublished(categoryId, brandId, normalized, PageRequest.of(page, size))
                    .stream()
                    .map(this::toSummary)
                    .toList();
        }
        List<Product> matched = match(categoryId, brandId, tokens);
        int from = Math.max(page, 0) * size;
        if (from >= matched.size()) {
            return List.of();
        }
        int to = Math.min(from + size, matched.size());
        return matched.subList(from, to).stream().map(this::toSummary).toList();
    }

    @Override
    public long count(String query, UUID categoryId, UUID brandId) {
        List<String> tokens = ProductTextSearch.tokenize(query);
        if (tokens.isEmpty()) {
            String normalized = normalizeQuery(query);
            return products.searchPublished(categoryId, brandId, normalized, PageRequest.of(0, 1))
                    .getTotalElements();
        }
        return match(categoryId, brandId, tokens).size();
    }

    private List<Product> match(UUID categoryId, UUID brandId, List<String> tokens) {
        return products.findAllPublished(categoryId, brandId).stream()
                .filter(product -> ProductTextSearch.score(product, tokens) > 0)
                .sorted(Comparator.comparingInt((Product product) -> ProductTextSearch.score(product, tokens))
                        .reversed())
                .toList();
    }

    private String normalizeQuery(String query) {
        String normalized = PersianTextNormalizer.normalize(query);
        return normalized == null || normalized.isBlank() ? null : normalized;
    }

    private ProductSummary toSummary(Product product) {
        return CatalogMapper.toSummary(
                product,
                variants.findByProductIdAndDeletedAtIsNull(product.getId()),
                images.findByProductIdOrderByDisplayOrderAsc(product.getId()));
    }
}