package ir.platform.order.domain.model;

public enum OrderStatus {
    AWAITING_PAYMENT,
    PAYMENT_FAILED,
    PARTIALLY_PAID,
    PAID,
    CANCELLED
}
