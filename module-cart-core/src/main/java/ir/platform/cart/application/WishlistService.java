package ir.platform.cart.application;

import ir.platform.cart.contracts.dto.WishlistItemResponse;
import ir.platform.cart.domain.model.Wishlist;
import ir.platform.cart.domain.model.WishlistItem;
import ir.platform.cart.infrastructure.persistence.WishlistItemJpaRepository;
import ir.platform.cart.infrastructure.persistence.WishlistJpaRepository;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class WishlistService {

    private final WishlistJpaRepository wishlists;
    private final WishlistItemJpaRepository items;

    public WishlistService(WishlistJpaRepository wishlists, WishlistItemJpaRepository items) {
        this.wishlists = wishlists;
        this.items = items;
    }

    @Transactional
    public List<WishlistItemResponse> list(UUID userId) {
        Wishlist wishlist = getOrCreate(userId);
        return items.findByWishlistIdOrderByAddedAtDesc(wishlist.getId()).stream()
                .map(item -> new WishlistItemResponse(item.getId(), item.getSku(), item.getAddedAt()))
                .toList();
    }

    @Transactional
    public WishlistItemResponse add(UUID userId, String sku) {
        Wishlist wishlist = getOrCreate(userId);
        WishlistItem item = items.findByWishlistIdAndSku(wishlist.getId(), sku)
                .orElseGet(() -> {
                    WishlistItem created = new WishlistItem();
                    created.setWishlist(wishlist);
                    created.setSku(sku);
                    return items.save(created);
                });
        return new WishlistItemResponse(item.getId(), item.getSku(), item.getAddedAt());
    }

    @Transactional
    public void remove(UUID userId, String sku) {
        Wishlist wishlist = getOrCreate(userId);
        WishlistItem item = items.findByWishlistIdAndSku(wishlist.getId(), sku)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));
        items.delete(item);
    }

    private Wishlist getOrCreate(UUID userId) {
        return wishlists.findByUserRefIdAndDeletedAtIsNull(userId)
                .orElseGet(() -> {
                    Wishlist wishlist = new Wishlist();
                    wishlist.setUserRefId(userId);
                    return wishlists.save(wishlist);
                });
    }
}
