package ir.platform.shared.kernel.web;

import java.time.OffsetDateTime;

public record ApiResponse<T>(T data, OffsetDateTime timestamp) {

    public static <T> ApiResponse<T> of(T data) {
        return new ApiResponse<>(data, OffsetDateTime.now());
    }
}
