package ir.platform.admin.application;

import ir.platform.admin.contracts.dto.AdminDashboardResponse;
import ir.platform.admin.contracts.dto.AdminOrderSummary;
import ir.platform.catalog.application.CatalogService;
import ir.platform.catalog.contracts.dto.ProductDetail;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.catalog.domain.model.ProductStatus;
import ir.platform.iam.application.UserService;
import ir.platform.order.application.OrderService;
import ir.platform.order.domain.model.OrderHeader;
import ir.platform.order.domain.model.OrderStatus;
import ir.platform.review.application.ReviewService;
import ir.platform.review.contracts.dto.ReviewResponse;
import ir.platform.review.domain.model.ModerationStatus;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AdminService {

    private static final String REVENUE_CURRENCY = "IRR";

    private final UserService userService;
    private final CatalogService catalogService;
    private final OrderService orderService;
    private final ReviewService reviewService;

    public AdminService(UserService userService,
                        CatalogService catalogService,
                        OrderService orderService,
                        ReviewService reviewService) {
        this.userService = userService;
        this.catalogService = catalogService;
        this.orderService = orderService;
        this.reviewService = reviewService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse dashboard() {
        java.util.Map<String, Long> ordersByStatus = orderService.countByStatus();
        long paidOrders = ordersByStatus.getOrDefault(OrderStatus.PAID.name(), 0L);
        BigDecimal paidRevenue = orderService.totalAmountByStatus(OrderStatus.PAID);
        BigDecimal averageOrderValue = paidOrders == 0
                ? BigDecimal.ZERO
                : paidRevenue.divide(BigDecimal.valueOf(paidOrders), 0, java.math.RoundingMode.HALF_UP);
        return new AdminDashboardResponse(
                userService.countAll(),
                catalogService.countAll(),
                catalogService.countByStatus(ProductStatus.PUBLISHED),
                orderService.countAll(),
                paidOrders,
                reviewService.countByStatus(ModerationStatus.PENDING),
                paidRevenue,
                averageOrderValue,
                REVENUE_CURRENCY,
                ordersByStatus);
    }

    @Transactional(readOnly = true)
    public Page<ProductSummary> products(String status, String search, Pageable pageable) {
        return catalogService.listProducts(parseProductStatus(status), null, search, pageable);
    }

    @Transactional
    public ProductDetail changeProductStatus(UUID productId, String status) {
        return catalogService.changeStatus(productId, requireProductStatus(status));
    }

    @Transactional(readOnly = true)
    public Page<AdminOrderSummary> orders(String status, Pageable pageable) {
        return orderService.listAll(parseOrderStatus(status), pageable).map(this::toOrderSummary);
    }

    @Transactional
    public AdminOrderSummary changeOrderStatus(UUID orderId, String status, UUID actor) {
        OrderHeader order = orderService.changeStatus(orderId, requireOrderStatus(status), actor);
        return toOrderSummary(order);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> reviews(String status, Pageable pageable) {
        return reviewService.listByStatus(parseModerationStatus(status), pageable);
    }

    @Transactional
    public ReviewResponse moderateReview(UUID reviewId, String status, UUID moderatorId) {
        return reviewService.moderate(moderatorId, reviewId, requireModerationStatus(status).name());
    }

    private AdminOrderSummary toOrderSummary(OrderHeader order) {
        return new AdminOrderSummary(
                order.getId(),
                order.getUserRefId(),
                order.getOrderStatus().name(),
                order.getTotalAmount(),
                order.getTotalCurrency(),
                order.getCreatedAt());
    }

    private static ProductStatus parseProductStatus(String value) {
        return blank(value) ? null : requireProductStatus(value);
    }

    private static ProductStatus requireProductStatus(String value) {
        try {
            return ProductStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessRuleViolationException("Unknown product status: " + value, "INVALID_PRODUCT_STATUS");
        }
    }

    private static OrderStatus parseOrderStatus(String value) {
        return blank(value) ? null : requireOrderStatus(value);
    }

    private static OrderStatus requireOrderStatus(String value) {
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessRuleViolationException("Unknown order status: " + value, "INVALID_ORDER_STATUS");
        }
    }

    private static ModerationStatus parseModerationStatus(String value) {
        return blank(value) ? ModerationStatus.PENDING : requireModerationStatus(value);
    }

    private static ModerationStatus requireModerationStatus(String value) {
        try {
            return ModerationStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new BusinessRuleViolationException("Unknown moderation status: " + value,
                    "INVALID_MODERATION_STATUS");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
