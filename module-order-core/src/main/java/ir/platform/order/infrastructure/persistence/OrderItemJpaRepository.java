package ir.platform.order.infrastructure.persistence;

import ir.platform.order.domain.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderItemJpaRepository extends JpaRepository<OrderItem, UUID> {

    List<OrderItem> findBySubOrderId(UUID subOrderId);
}
