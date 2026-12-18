package ir.platform.pricing.infrastructure.persistence;

import ir.platform.pricing.domain.model.PriceRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PriceRuleJpaRepository extends JpaRepository<PriceRule, UUID> {

    List<PriceRule> findAllByDeletedAtIsNullOrderByCreatedAtDesc();

    List<PriceRule> findAllByActiveIsTrueAndDeletedAtIsNull();
}
