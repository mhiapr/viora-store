package ir.platform.shared.kernel.exception;

import ir.platform.shared.kernel.i18n.Messages;

import java.util.List;

public final class PersianErrorMessages {

    private static final List<String[]> BY_MESSAGE = List.of(
            new String[]{"Insufficient stock", "error.match.insufficientStock"},
            new String[]{"Invalid credentials", "error.match.invalidCredentials"},
            new String[]{"Account is not active", "error.match.accountInactive"},
            new String[]{"Account not found", "error.match.accountNotFound"},
            new String[]{"Invalid or expired OTP", "error.match.invalidOtp"},
            new String[]{"Refresh token", "error.match.refreshToken"},
            new String[]{"Invalid refresh token", "error.match.refreshToken"},
            new String[]{"Coupon is not applicable", "error.match.couponNotApplicable"},
            new String[]{"Coupon code already exists", "error.match.couponExists"},
            new String[]{"Coupon not found", "error.match.couponNotFound"},
            new String[]{"Product not found", "error.match.productNotFound"},
            new String[]{"Order not found", "error.match.orderNotFound"},
            new String[]{"Cart item not found", "error.match.cartItemNotFound"},
            new String[]{"Cart not found", "error.match.cartNotFound"},
            new String[]{"Cannot pay a cancelled order", "error.match.cannotPayCancelled"},
            new String[]{"Paid orders cannot be cancelled", "error.match.paidCannotCancel"},
            new String[]{"Reservation is not active", "error.match.reservationNotActive"},
            new String[]{"Reservation quantity must be positive", "error.match.reservationQuantity"},
            new String[]{"Reservation TTL", "error.match.reservationTtl"},
            new String[]{"Warehouse already exists", "error.match.warehouseExists"},
            new String[]{"Warehouse not found", "error.match.warehouseNotFound"},
            new String[]{"Stock item", "error.match.stockItemNotFound"},
            new String[]{"Phone number already registered", "error.match.phoneRegistered"},
            new String[]{"Email already registered", "error.match.emailRegistered"},
            new String[]{"Phone number must be verified", "error.match.phoneNotVerified"},
            new String[]{"Authentication required", "error.match.authenticationRequired"},
            new String[]{"Invalid token", "error.match.invalidToken"},
            new String[]{"Template code already exists", "error.match.templateExists"},
            new String[]{"Notification template not found", "error.match.templateNotFound"},
            new String[]{"Unknown notification channel", "error.match.unknownChannel"},
            new String[]{"Unknown discount type", "error.match.unknownDiscountType"},
            new String[]{"Percentage discount cannot exceed", "error.match.percentageTooHigh"},
            new String[]{"Coupon valid-until", "error.match.couponValidUntil"},
            new String[]{"Price rule must target", "error.match.priceRuleTarget"},
            new String[]{"Review", "error.match.reviewNotFound"},
            new String[]{"Address", "error.match.addressNotFound"},
            new String[]{"Wallet", "error.match.walletNotFound"},
            new String[]{"Return", "error.match.returnNotFound"},
            new String[]{"Payment", "error.match.paymentNotFound"},
            new String[]{"Vendor", "error.match.vendorNotFound"},
            new String[]{"Category", "error.match.categoryNotFound"},
            new String[]{"Brand", "error.match.brandNotFound"},
            new String[]{"Variant", "error.match.variantNotFound"},
            new String[]{"User not found", "error.match.userNotFound"},
            new String[]{"Photo limit", "error.match.photoLimit"},
            new String[]{"File is empty", "error.match.fileEmpty"},
            new String[]{"Unsupported", "error.match.unsupportedFile"},
            new String[]{"Price alert", "error.match.priceAlertNotFound"},
            new String[]{"Product slug already exists", "error.match.productSlugExists"},
            new String[]{"Category slug already exists", "error.match.categorySlugExists"},
            new String[]{"Brand slug already exists", "error.match.brandSlugExists"},
            new String[]{"must have at least one variant", "error.match.variantRequired"});

    private PersianErrorMessages() {
    }

    public static String resolve(String errorCode, String originalMessage) {
        if (originalMessage != null && containsPersian(originalMessage)) {
            return originalMessage;
        }
        if (originalMessage != null) {
            for (String[] entry : BY_MESSAGE) {
                if (originalMessage.contains(entry[0])) {
                    return Messages.get(entry[1]);
                }
            }
        }
        if (errorCode != null) {
            String key = "error.code." + errorCode;
            String mapped = Messages.get(key);
            if (!key.equals(mapped)) {
                return mapped;
            }
        }
        return Messages.get("error.default");
    }

    public static String resolveValidation(String field, String defaultMessage) {
        if (defaultMessage != null && containsPersian(defaultMessage)) {
            return defaultMessage;
        }
        String label = field == null ? null : fieldLabel(field);
        String message = defaultMessage == null ? "" : defaultMessage;
        String reason;
        if (message.contains("must not be blank") || message.contains("must not be empty")
                || message.contains("must not be null")) {
            reason = Messages.get("error.validation.required");
        } else if (message.contains("size must be between") || message.contains("length must be between")) {
            reason = Messages.get("error.validation.size");
        } else if (message.contains("must be greater than") || message.contains("must be positive")) {
            reason = Messages.get("error.validation.greater");
        } else if (message.contains("must be less than")) {
            reason = Messages.get("error.validation.less");
        } else if (message.contains("valid") || message.contains("Email") || message.contains("email")) {
            reason = Messages.get("error.validation.invalid");
        } else if (message.contains("must not be")) {
            reason = Messages.get("error.validation.notValid");
        } else {
            reason = Messages.get("error.validation.generic");
        }
        if (label != null) {
            return label + " " + reason + ".";
        }
        return Messages.get("error.validation.field", reason);
    }

    private static String fieldLabel(String field) {
        String key = "error.field." + field;
        String value = Messages.get(key);
        return key.equals(value) ? null : value;
    }

    private static boolean containsPersian(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '\u0600' && c <= '\u06FF') {
                return true;
            }
        }
        return false;
    }
}