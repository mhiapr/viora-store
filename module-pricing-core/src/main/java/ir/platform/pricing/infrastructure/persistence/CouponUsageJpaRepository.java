package ir.platform.pricing.infrastructure.persistence;

import ir.platform.pricing.domain.model.CouponUsage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CouponUsageJpaRepository extends JpaRepository<CouponUsage, UUID> {

    long countByCouponId(UUID couponId);

    long countByCouponIdAndUserRefId(UUID couponId, UUID userRefId);

    List<CouponUsage> findByCouponIdOrderByUsedAtDesc(UUID couponId);
}
