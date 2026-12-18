package ir.platform.cart.infrastructure.persistence;

import ir.platform.cart.domain.model.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WishlistJpaRepository extends JpaRepository<Wishlist, UUID> {

    Optional<Wishlist> findByUserRefIdAndDeletedAtIsNull(UUID userRefId);
}
