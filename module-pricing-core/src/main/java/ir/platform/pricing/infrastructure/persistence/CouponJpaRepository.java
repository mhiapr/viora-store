package ir.platform.pricing.infrastructure.persistence;

import ir.platform.pricing.domain.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CouponJpaRepository extends JpaRepository<Coupon, UUID> {

    Optional<Coupon> findByCodeAndDeletedAtIsNull(String code);

    List<Coupon> findAllByDeletedAtIsNullOrderByCodeAsc();

    boolean existsByCodeAndDeletedAtIsNull(String code);
}
