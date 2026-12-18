package ir.platform.cart.api;

import ir.platform.cart.application.CartService;
import ir.platform.cart.application.WishlistService;
import ir.platform.cart.contracts.dto.AddCartItemRequest;
import ir.platform.cart.contracts.dto.CartResponse;
import ir.platform.cart.contracts.dto.UpdateCartItemRequest;
import ir.platform.cart.contracts.dto.WishlistItemResponse;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final WishlistService wishlistService;

    public CartController(CartService cartService, WishlistService wishlistService) {
        this.cartService = cartService;
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public ApiResponse<CartResponse> get(Authentication authentication) {
        return ApiResponse.of(cartService.getOrCreate(userId(authentication), null));
    }

    @PostMapping("/items")
    public ApiResponse<CartResponse> addItem(Authentication authentication,
                                             @Valid @RequestBody AddCartItemRequest request) {
        return ApiResponse.of(cartService.addItem(userId(authentication), null, request));
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<CartResponse> updateItem(Authentication authentication,
                                                @PathVariable UUID itemId,
                                                @Valid @RequestBody UpdateCartItemRequest request) {
        return ApiResponse.of(cartService.updateItem(userId(authentication), null, itemId, request.quantity()));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<CartResponse> removeItem(Authentication authentication, @PathVariable UUID itemId) {
        return ApiResponse.of(cartService.removeItem(userId(authentication), null, itemId));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Authentication authentication) {
        cartService.clear(userId(authentication), null);
    }

    @GetMapping("/wishlist")
    public ApiResponse<List<WishlistItemResponse>> wishlist(Authentication authentication) {
        return ApiResponse.of(wishlistService.list(userId(authentication)));
    }

    @PostMapping("/wishlist/{sku}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WishlistItemResponse> addWishlist(Authentication authentication, @PathVariable String sku) {
        return ApiResponse.of(wishlistService.add(userId(authentication), sku));
    }

    @DeleteMapping("/wishlist/{sku}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeWishlist(Authentication authentication, @PathVariable String sku) {
        wishlistService.remove(userId(authentication), sku);
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
