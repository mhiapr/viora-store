package ir.platform.catalog.application;

import ir.platform.catalog.contracts.dto.AddImageRequest;
import ir.platform.catalog.contracts.dto.BrandResponse;
import ir.platform.catalog.contracts.dto.CategoryResponse;
import ir.platform.catalog.contracts.dto.CreateBrandRequest;
import ir.platform.catalog.contracts.dto.CreateCategoryRequest;
import ir.platform.catalog.contracts.dto.CreateProductRequest;
import ir.platform.catalog.contracts.dto.CreateVariantRequest;
import ir.platform.catalog.contracts.dto.ProductDetail;
import ir.platform.catalog.contracts.dto.ProductAvailabilityResponse;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.catalog.contracts.dto.CreatePriceAlertRequest;
import ir.platform.catalog.contracts.dto.PriceAlertResponse;
import ir.platform.catalog.contracts.dto.VariantResponse;
import ir.platform.catalog.domain.model.Brand;
import ir.platform.catalog.domain.model.Category;
import ir.platform.catalog.domain.model.Product;
import ir.platform.catalog.domain.model.ProductImage;
import ir.platform.catalog.domain.model.ProductStatus;
import ir.platform.catalog.domain.model.PriceAlert;
import ir.platform.catalog.domain.model.Variant;
import ir.platform.catalog.infrastructure.persistence.BrandJpaRepository;
import ir.platform.catalog.infrastructure.persistence.CategoryJpaRepository;
import ir.platform.catalog.infrastructure.persistence.ProductImageJpaRepository;
import ir.platform.catalog.infrastructure.persistence.ProductJpaRepository;
import ir.platform.catalog.infrastructure.persistence.PriceAlertJpaRepository;
import ir.platform.catalog.infrastructure.persistence.VariantJpaRepository;
import ir.platform.inventory.contracts.port.InventoryPort;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.math.BigDecimal;

@Service
public class CatalogService {

    private final CategoryJpaRepository categories;
    private final BrandJpaRepository brands;
    private final ProductJpaRepository products;
    private final VariantJpaRepository variants;
    private final ProductImageJpaRepository images;
    private final InventoryPort inventory;
    private final PriceAlertJpaRepository priceAlerts;

    public CatalogService(CategoryJpaRepository categories,
                          BrandJpaRepository brands,
                          ProductJpaRepository products,
                          VariantJpaRepository variants,
                          ProductImageJpaRepository images,
                          InventoryPort inventory,
                          PriceAlertJpaRepository priceAlerts) {
        this.categories = categories;
        this.brands = brands;
        this.products = products;
        this.variants = variants;
        this.images = images;
        this.inventory = inventory;
        this.priceAlerts = priceAlerts;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categories.findByActiveTrueAndDeletedAtIsNullOrderByDisplayOrderAsc().stream()
                .map(CatalogMapper::toCategory)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        if (categories.findBySlugAndDeletedAtIsNull(request.slug()).isPresent()) {
            throw new ConflictException("Category slug already exists", "CATEGORY_SLUG_EXISTS");
        }
        Category category = new Category();
        category.setParentId(request.parentId());
        category.setName(request.name());
        category.setSlug(request.slug());
        category.setDisplayOrder(request.displayOrder());
        category.setActive(true);
        categories.save(category);
        return CatalogMapper.toCategory(category);
    }

    @Transactional(readOnly = true)
    public List<BrandResponse> listBrands() {
        return brands.findByActiveTrueAndDeletedAtIsNullOrderByNameAsc().stream()
                .map(CatalogMapper::toBrand)
                .toList();
    }

    @Transactional
    public BrandResponse createBrand(CreateBrandRequest request) {
        if (brands.findBySlugAndDeletedAtIsNull(request.slug()).isPresent()) {
            throw new ConflictException("Brand slug already exists", "BRAND_SLUG_EXISTS");
        }
        Brand brand = new Brand();
        brand.setName(request.name());
        brand.setSlug(request.slug());
        brand.setLogoUrl(request.logoUrl());
        brand.setActive(true);
        brands.save(brand);
        return CatalogMapper.toBrand(brand);
    }

    @Transactional(readOnly = true)
    public Page<ProductSummary> listProducts(ProductStatus status, UUID categoryId, String search, Pageable pageable) {
        String trimmed = blankToNull(search);
        List<String> tokens = ProductTextSearch.tokenize(trimmed);
        if (tokens.isEmpty()) {
            return products.search(status, categoryId, trimmed, pageable)
                    .map(product -> CatalogMapper.toSummary(
                            product,
                            variants.findByProductIdAndDeletedAtIsNull(product.getId()),
                            images.findByProductIdOrderByDisplayOrderAsc(product.getId())));
        }
        List<Product> all = products.search(status, categoryId, null, Pageable.unpaged()).getContent();
        List<Product> matched = all.stream()
                .filter(product -> ProductTextSearch.score(product, tokens) > 0)
                .sorted(Comparator.comparingInt((Product product) -> ProductTextSearch.score(product, tokens))
                        .reversed())
                .toList();
        int from = (int) pageable.getOffset();
        List<ProductSummary> content = from >= matched.size()
                ? List.of()
                : matched.subList(from, Math.min(from + pageable.getPageSize(), matched.size())).stream()
                        .map(product -> CatalogMapper.toSummary(
                                product,
                                variants.findByProductIdAndDeletedAtIsNull(product.getId()),
                                images.findByProductIdOrderByDisplayOrderAsc(product.getId())))
                        .toList();
        return new PageImpl<>(content, pageable, matched.size());
    }

    @Transactional(readOnly = true)
    public ProductDetail getBySlug(String slug) {
        Product product = products.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return toDetail(product);
    }

    @Transactional(readOnly = true)
    public ProductDetail getById(UUID id) {
        Product product = products.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        return toDetail(product);
    }

    @Transactional
    public ProductDetail updateDescription(UUID id, String description) {
        Product product = products.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setDescription(description == null ? null : description.trim());
        products.save(product);
        return toDetail(product);
    }

    @Transactional(readOnly = true)
    public ProductAvailabilityResponse availabilityBySlug(String slug) {
        Product product = products.findBySlugAndDeletedAtIsNull(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        List<ProductAvailabilityResponse.VariantAvailability> availabilityItems =
                variants.findByProductIdAndDeletedAtIsNull(product.getId()).stream()
                        .map(variant -> new ProductAvailabilityResponse.VariantAvailability(
                                variant.getSku(),
                                inventory.available(variant.getSku()),
                                inventory.isTracked(variant.getSku()),
                                inventory.lowStock(variant.getSku())))
                        .toList();
        return new ProductAvailabilityResponse(product.getSlug(), availabilityItems);
    }

    @Transactional
    public PriceAlertResponse createPriceAlert(UUID userId, CreatePriceAlertRequest request) {
        if (userId == null) {
            throw new UnauthorizedException("Authentication required");
        }
        PriceAlert alert = new PriceAlert();
        alert.setUserRefId(userId);
        alert.setSku(request.sku().trim());
        alert.setTargetPrice(request.targetPrice());
        alert.setCurrency(request.currency() == null || request.currency().isBlank()
                ? "IRR"
                : request.currency().trim().toUpperCase());
        alert.setNotified(false);
        return toAlertResponse(priceAlerts.save(alert));
    }

    @Transactional
    public List<PriceAlertResponse> listPriceAlerts(UUID userId) {
        if (userId == null) {
            throw new UnauthorizedException("Authentication required");
        }
        List<PriceAlert> alerts = priceAlerts.findByUserRefIdAndDeletedAtIsNullOrderByCreatedAtDesc(userId);
        for (PriceAlert alert : alerts) {
            if (currentPrice(alert.getSku()).compareTo(alert.getTargetPrice()) <= 0 && !alert.isNotified()) {
                alert.setNotified(true);
                priceAlerts.save(alert);
            }
        }
        return alerts.stream().map(this::toAlertResponse).toList();
    }

    @Transactional
    public void deletePriceAlert(UUID userId, UUID alertId) {
        if (userId == null) {
            throw new UnauthorizedException("Authentication required");
        }
        PriceAlert alert = priceAlerts.findByIdAndDeletedAtIsNull(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Price alert not found"));
        if (!alert.getUserRefId().equals(userId)) {
            throw new UnauthorizedException("Price alert belongs to another user");
        }
        alert.setDeletedAt(java.time.OffsetDateTime.now());
        priceAlerts.save(alert);
    }

    private BigDecimal currentPrice(String sku) {
        return variants.findFirstBySkuAndDeletedAtIsNull(sku)
                .map(Variant::getBasePriceAmount)
                .orElse(null);
    }

    private PriceAlertResponse toAlertResponse(PriceAlert alert) {
        BigDecimal price = currentPrice(alert.getSku());
        boolean matched = price != null && price.compareTo(alert.getTargetPrice()) <= 0;
        return new PriceAlertResponse(
                alert.getId(),
                alert.getSku(),
                alert.getTargetPrice(),
                alert.getCurrency(),
                alert.isNotified(),
                matched,
                alert.getCreatedAt());
    }

    @Transactional
    public ProductDetail createProduct(CreateProductRequest request) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        if (products.findBySlugAndDeletedAtIsNull(request.slug()).isPresent()) {
            throw new ConflictException("Product slug already exists", "PRODUCT_SLUG_EXISTS");
        }
        Product product = new Product();
        product.setCategoryId(category.getId());
        product.setBrandId(request.brandId());
        product.setVendorRefId(request.vendorRefId());
        product.setTitle(request.title());
        product.setSlug(request.slug());
        product.setDescription(request.description());
        product.setStatus(parseStatus(request.status()));
        products.save(product);
        return toDetail(product);
    }

    @Transactional
    public VariantResponse addVariant(UUID productId, CreateVariantRequest request) {
        Product product = products.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        Variant variant = new Variant();
        variant.setProduct(product);
        variant.setSku(request.sku());
        variant.setAttributes(request.attributes() == null ? new java.util.HashMap<>() : request.attributes());
        variant.setBasePriceAmount(request.basePriceAmount());
        variant.setBasePriceCurrency(
                request.basePriceCurrency() == null || request.basePriceCurrency().isBlank()
                        ? "IRR"
                        : request.basePriceCurrency().toUpperCase());
        variant.setActive(true);
        variants.save(variant);
        return CatalogMapper.toVariant(variant);
    }

    @Transactional
    public void addImage(UUID productId, AddImageRequest request) {
        Product product = products.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        ProductImage image = new ProductImage();
        image.setProduct(product);
        image.setUrl(request.url());
        image.setDisplayOrder(request.displayOrder());
        image.setPrimary(request.primary());
        images.save(image);
    }

    @Transactional
    public ProductDetail publish(UUID productId) {
        Product product = products.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (variants.findByProductIdAndDeletedAtIsNull(productId).isEmpty()) {
            throw new ConflictException("Product must have at least one variant before publishing",
                    "PRODUCT_HAS_NO_VARIANTS");
        }
        product.setStatus(ProductStatus.PUBLISHED);
        products.save(product);
        return toDetail(product);
    }

    @Transactional
    public ProductDetail changeStatus(UUID productId, ProductStatus status) {
        Product product = products.findByIdAndDeletedAtIsNull(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (status == ProductStatus.PUBLISHED && variants.findByProductIdAndDeletedAtIsNull(productId).isEmpty()) {
            throw new ConflictException("Product must have at least one variant before publishing",
                    "PRODUCT_HAS_NO_VARIANTS");
        }
        product.setStatus(status);
        products.save(product);
        return toDetail(product);
    }

    @Transactional(readOnly = true)
    public long countAll() {
        return products.countByDeletedAtIsNull();
    }

    @Transactional(readOnly = true)
    public long countByStatus(ProductStatus status) {
        return products.countByStatusAndDeletedAtIsNull(status);
    }

    private ProductDetail toDetail(Product product) {
        Category category = categories.findById(product.getCategoryId()).orElse(null);
        Brand brand = product.getBrandId() == null ? null : brands.findById(product.getBrandId()).orElse(null);
        List<String> imageUrls = images.findByProductIdOrderByDisplayOrderAsc(product.getId()).stream()
                .map(ProductImage::getUrl)
                .toList();
        List<VariantResponse> variantResponses = variants.findByProductIdAndDeletedAtIsNull(product.getId()).stream()
                .map(CatalogMapper::toVariant)
                .toList();
        return new ProductDetail(
                product.getId(),
                product.getTitle(),
                product.getSlug(),
                product.getDescription(),
                product.getStatus().name(),
                category == null ? null : CatalogMapper.toCategory(category),
                brand == null ? null : CatalogMapper.toBrand(brand),
                imageUrls,
                variantResponses);
    }

    private static ProductStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return ProductStatus.DRAFT;
        }
        try {
            return ProductStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return ProductStatus.DRAFT;
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
