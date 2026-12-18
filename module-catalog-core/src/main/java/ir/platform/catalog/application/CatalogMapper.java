package ir.platform.catalog.application;

import ir.platform.catalog.contracts.dto.BrandResponse;
import ir.platform.catalog.contracts.dto.CategoryResponse;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.catalog.contracts.dto.VariantResponse;
import ir.platform.catalog.domain.model.Brand;
import ir.platform.catalog.domain.model.Category;
import ir.platform.catalog.domain.model.Product;
import ir.platform.catalog.domain.model.ProductImage;
import ir.platform.catalog.domain.model.Variant;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public final class CatalogMapper {

    private CatalogMapper() {
    }

    public static CategoryResponse toCategory(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getParentId(),
                category.getName(),
                category.getSlug(),
                category.getDisplayOrder(),
                category.isActive());
    }

    public static BrandResponse toBrand(Brand brand) {
        return new BrandResponse(
                brand.getId(),
                brand.getName(),
                brand.getSlug(),
                brand.getLogoUrl(),
                brand.isActive());
    }

    public static VariantResponse toVariant(Variant variant) {
        return new VariantResponse(
                variant.getId(),
                variant.getSku(),
                variant.getAttributes(),
                variant.getBasePriceAmount(),
                variant.getBasePriceCurrency(),
                variant.isActive());
    }

    public static ProductSummary toSummary(Product product, List<Variant> variants, List<ProductImage> images) {
        BigDecimal minPrice = variants.stream()
                .filter(Variant::isActive)
                .map(Variant::getBasePriceAmount)
                .min(Comparator.naturalOrder())
                .orElse(null);
        String currency = variants.stream()
                .filter(Variant::isActive)
                .map(Variant::getBasePriceCurrency)
                .findFirst()
                .orElse("IRR");
        String primaryImage = images.stream()
                .filter(ProductImage::isPrimary)
                .map(ProductImage::getUrl)
                .findFirst()
                .orElseGet(() -> images.stream().findFirst().map(ProductImage::getUrl).orElse(null));

        return new ProductSummary(
                product.getId(),
                product.getTitle(),
                product.getSlug(),
                product.getStatus().name(),
                product.getCategoryId(),
                product.getBrandId(),
                primaryImage,
                minPrice,
                currency);
    }
}
