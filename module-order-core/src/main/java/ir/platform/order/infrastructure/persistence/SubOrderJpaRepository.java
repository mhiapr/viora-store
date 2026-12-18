package ir.platform.order.infrastructure.persistence;

import ir.platform.order.domain.model.SubOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubOrderJpaRepository extends JpaRepository<SubOrder, UUID> {

    List<SubOrder> findByOrderId(UUID orderId);
}
