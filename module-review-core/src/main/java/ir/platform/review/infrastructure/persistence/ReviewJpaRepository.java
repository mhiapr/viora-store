package ir.platform.review.infrastructure.persistence;

import ir.platform.review.domain.model.ModerationStatus;
import ir.platform.review.domain.model.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ReviewJpaRepository extends JpaRepository<Review, UUID> {

    Page<Review> findByProductRefIdAndModerationStatusAndDeletedAtIsNull(
            UUID productRefId, ModerationStatus status, Pageable pageable);

    Optional<Review> findByIdAndUserRefIdAndDeletedAtIsNull(UUID id, UUID userRefId);

    boolean existsByOrderItemRefId(UUID orderItemRefId);

    Page<Review> findByModerationStatusAndDeletedAtIsNull(ModerationStatus status, Pageable pageable);

    long countByModerationStatusAndDeletedAtIsNull(ModerationStatus status);

    @Query("""
            select count(r), coalesce(avg(r.rating), 0)
            from Review r
            where r.productRefId = :productRefId
              and r.moderationStatus = :status
              and r.deletedAt is null
            """)
    Object[] summarize(@Param("productRefId") UUID productRefId, @Param("status") ModerationStatus status);
}
