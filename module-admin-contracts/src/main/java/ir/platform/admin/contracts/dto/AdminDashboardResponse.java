package ir.platform.admin.contracts.dto;

import java.math.BigDecimal;
import java.util.Map;

public record AdminDashboardResponse(
        long totalUsers,
        long totalProducts,
        long publishedProducts,
        long totalOrders,
        long paidOrders,
        long pendingReviews,
        BigDecimal paidRevenue,
        BigDecimal averageOrderValue,
        String revenueCurrency,
        Map<String, Long> ordersByStatus
) {
}
