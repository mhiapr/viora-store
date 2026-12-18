package ir.platform.cart.infrastructure.persistence;

import ir.platform.cart.domain.model.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CartJpaRepository extends JpaRepository<Cart, UUID> {

    Optional<Cart> findByUserRefIdAndStatusAndDeletedAtIsNull(UUID userRefId, String status);

    Optional<Cart> findBySessionTokenAndStatusAndDeletedAtIsNull(String sessionToken, String status);
}
