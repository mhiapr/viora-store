package ir.platform.cart.infrastructure.persistence;

import ir.platform.cart.domain.model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CartItemJpaRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findByCartIdOrderByCreatedAtAsc(UUID cartId);

    Optional<CartItem> findByCartIdAndSku(UUID cartId, String sku);

    Optional<CartItem> findByIdAndCartId(UUID id, UUID cartId);
}
