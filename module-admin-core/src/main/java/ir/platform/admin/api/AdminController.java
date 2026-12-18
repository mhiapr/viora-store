package ir.platform.admin.api;

import ir.platform.admin.application.AdminService;
import ir.platform.admin.contracts.dto.AdminDashboardResponse;
import ir.platform.admin.contracts.dto.AdminOrderStatusRequest;
import ir.platform.admin.contracts.dto.AdminOrderSummary;
import ir.platform.admin.contracts.dto.AdminProductStatusRequest;
import ir.platform.admin.contracts.dto.AdminReviewStatusRequest;
import ir.platform.catalog.contracts.dto.ProductDetail;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.review.contracts.dto.ReviewResponse;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.shared.kernel.web.PageRequestParams;
import ir.platform.shared.kernel.web.PagedResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardResponse> dashboard() {
        return ApiResponse.of(adminService.dashboard());
    }

    @GetMapping("/products")
    public PagedResponse<ProductSummary> products(@RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String search,
                                                  @ModelAttribute PageRequestParams params) {
        return PagedResponse.of(adminService.products(
                status, search, params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @PatchMapping("/products/{productId}/status")
    public ApiResponse<ProductDetail> changeProductStatus(@PathVariable UUID productId,
                                                          @Valid @RequestBody AdminProductStatusRequest request) {
        return ApiResponse.of(adminService.changeProductStatus(productId, request.status()));
    }

    @GetMapping("/orders")
    public PagedResponse<AdminOrderSummary> orders(@RequestParam(required = false) String status,
                                                   @ModelAttribute PageRequestParams params) {
        return PagedResponse.of(adminService.orders(
                status, params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @PatchMapping("/orders/{orderId}/status")
    public ApiResponse<AdminOrderSummary> changeOrderStatus(Authentication authentication,
                                                            @PathVariable UUID orderId,
                                                            @Valid @RequestBody AdminOrderStatusRequest request) {
        return ApiResponse.of(adminService.changeOrderStatus(orderId, request.status(), userId(authentication)));
    }

    @GetMapping("/reviews")
    public PagedResponse<ReviewResponse> reviews(@RequestParam(required = false) String status,
                                                 @ModelAttribute PageRequestParams params) {
        return PagedResponse.of(adminService.reviews(
                status, params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @PatchMapping("/reviews/{reviewId}/status")
    public ApiResponse<ReviewResponse> moderateReview(Authentication authentication,
                                                      @PathVariable UUID reviewId,
                                                      @Valid @RequestBody AdminReviewStatusRequest request) {
        return ApiResponse.of(adminService.moderateReview(reviewId, request.status(), userId(authentication)));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
