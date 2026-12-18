package ir.platform.order.api;

import ir.platform.order.application.OrderService;
import ir.platform.order.contracts.dto.OrderResponse;
import ir.platform.order.contracts.dto.PlaceOrderRequest;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.shared.kernel.web.PageRequestParams;
import ir.platform.shared.kernel.web.PagedResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> place(Authentication authentication,
                                            @Valid @RequestBody PlaceOrderRequest request) {
        return ApiResponse.of(orderService.placeOrder(userId(authentication), request));
    }

    @GetMapping
    public PagedResponse<OrderResponse> list(Authentication authentication,
                                             @ModelAttribute PageRequestParams params) {
        return PagedResponse.of(orderService.list(
                userId(authentication), params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> get(Authentication authentication, @PathVariable UUID orderId) {
        return ApiResponse.of(orderService.get(userId(authentication), orderId));
    }

    @PostMapping("/{orderId}/cancel")
    public ApiResponse<OrderResponse> cancel(Authentication authentication, @PathVariable UUID orderId) {
        return ApiResponse.of(orderService.cancel(userId(authentication), orderId));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
