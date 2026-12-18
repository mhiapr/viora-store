package ir.platform.cart.infrastructure.persistence;

import ir.platform.cart.domain.model.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WishlistItemJpaRepository extends JpaRepository<WishlistItem, UUID> {

    List<WishlistItem> findByWishlistIdOrderByAddedAtDesc(UUID wishlistId);

    Optional<WishlistItem> findByWishlistIdAndSku(UUID wishlistId, String sku);
}
