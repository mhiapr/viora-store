package ir.platform.catalog.api;

import ir.platform.catalog.application.CatalogService;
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
import ir.platform.catalog.domain.model.ProductStatus;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.PageRequestParams;
import ir.platform.shared.kernel.web.PagedResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/products")
    public PagedResponse<ProductSummary> listProducts(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) String search,
            @ModelAttribute PageRequestParams params) {
        ProductStatus productStatus = parseStatus(status);
        return PagedResponse.of(catalogService.listProducts(
                productStatus, categoryId, search, params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @GetMapping("/products/{slug}")
    public ApiResponse<ProductDetail> getProduct(@PathVariable String slug) {
        return ApiResponse.of(catalogService.getBySlug(slug));
    }

    @GetMapping("/products/{slug}/availability")
    public ApiResponse<ProductAvailabilityResponse> getProductAvailability(@PathVariable String slug) {
        return ApiResponse.of(catalogService.availabilityBySlug(slug));
    }

    @PostMapping("/price-alerts")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PriceAlertResponse> createPriceAlert(Authentication authentication,
                                                            @Valid @RequestBody CreatePriceAlertRequest request) {
        return ApiResponse.of(catalogService.createPriceAlert(userId(authentication), request));
    }

    @GetMapping("/price-alerts/me")
    public ApiResponse<List<PriceAlertResponse>> myPriceAlerts(Authentication authentication) {
        return ApiResponse.of(catalogService.listPriceAlerts(userId(authentication)));
    }

    @DeleteMapping("/price-alerts/{alertId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePriceAlert(Authentication authentication, @PathVariable UUID alertId) {
        catalogService.deletePriceAlert(userId(authentication), alertId);
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }

    @GetMapping("/categories")
    public ApiResponse<List<CategoryResponse>> listCategories() {
        return ApiResponse.of(catalogService.listCategories());
    }

    @GetMapping("/brands")
    public ApiResponse<List<BrandResponse>> listBrands() {
        return ApiResponse.of(catalogService.listBrands());
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CategoryResponse> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        return ApiResponse.of(catalogService.createCategory(request));
    }

    @PostMapping("/brands")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BrandResponse> createBrand(@Valid @RequestBody CreateBrandRequest request) {
        return ApiResponse.of(catalogService.createBrand(request));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductDetail> createProduct(@Valid @RequestBody CreateProductRequest request) {
        return ApiResponse.of(catalogService.createProduct(request));
    }

    @PostMapping("/products/{productId}/variants")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VariantResponse> addVariant(@PathVariable UUID productId,
                                                   @Valid @RequestBody CreateVariantRequest request) {
        return ApiResponse.of(catalogService.addVariant(productId, request));
    }

    @PostMapping("/products/{productId}/images")
    @ResponseStatus(HttpStatus.CREATED)
    public void addImage(@PathVariable UUID productId, @Valid @RequestBody AddImageRequest request) {
        catalogService.addImage(productId, request);
    }

    @PostMapping("/products/{productId}/publish")
    public ApiResponse<ProductDetail> publish(@PathVariable UUID productId) {
        return ApiResponse.of(catalogService.publish(productId));
    }

    private static ProductStatus parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return ProductStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
