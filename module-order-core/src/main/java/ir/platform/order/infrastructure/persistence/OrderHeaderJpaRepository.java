package ir.platform.order.infrastructure.persistence;

import ir.platform.order.domain.model.OrderHeader;
import ir.platform.order.domain.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderHeaderJpaRepository extends JpaRepository<OrderHeader, UUID> {

    Optional<OrderHeader> findByIdAndUserRefId(UUID id, UUID userRefId);

    Optional<OrderHeader> findByIdempotencyKey(String idempotencyKey);

    Page<OrderHeader> findByUserRefIdOrderByCreatedAtDesc(UUID userRefId, Pageable pageable);

    Page<OrderHeader> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<OrderHeader> findByOrderStatusOrderByCreatedAtDesc(OrderStatus status, Pageable pageable);

    @Query("select coalesce(sum(o.totalAmount), 0) from OrderHeader o where o.orderStatus = :status")
    BigDecimal sumTotalAmountByStatus(@Param("status") OrderStatus status);

    @Query("select o.orderStatus, count(o) from OrderHeader o group by o.orderStatus")
    List<Object[]> countGroupByStatus();
}
