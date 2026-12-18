package ir.platform.review.application;

import ir.platform.review.contracts.dto.CreateReviewRequest;
import ir.platform.review.contracts.dto.ReviewResponse;
import ir.platform.review.contracts.dto.ReviewSummary;
import ir.platform.review.domain.model.ModerationStatus;
import ir.platform.review.domain.model.Review;
import ir.platform.review.infrastructure.persistence.ReviewJpaRepository;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class ReviewService {

    private final ReviewJpaRepository reviews;

    public ReviewService(ReviewJpaRepository reviews) {
        this.reviews = reviews;
    }

    @Transactional
    public ReviewResponse create(UUID userId, CreateReviewRequest request) {
        if (reviews.existsByOrderItemRefId(request.orderItemRefId())) {
            throw new ConflictException("A review already exists for this order item", "REVIEW_ALREADY_EXISTS");
        }
        Review review = new Review();
        review.setUserRefId(userId);
        review.setProductRefId(request.productRefId());
        review.setOrderItemRefId(request.orderItemRefId());
        review.setRating(request.rating());
        review.setComment(request.comment());
        review.setModerationStatus(ModerationStatus.PENDING);
        reviews.save(review);
        return toResponse(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> listApproved(UUID productRefId, Pageable pageable) {
        return reviews.findByProductRefIdAndModerationStatusAndDeletedAtIsNull(
                productRefId, ModerationStatus.APPROVED, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ReviewSummary summarize(UUID productRefId) {
        Object[] result = reviews.summarize(productRefId, ModerationStatus.APPROVED);
        if (result == null || result.length == 0) {
            return new ReviewSummary(productRefId, 0.0, 0L);
        }
        Object[] row = result[0] instanceof Object[] nested ? nested : result;
        long count = ((Number) row[0]).longValue();
        double average = ((Number) row[1]).doubleValue();
        return new ReviewSummary(productRefId, average, count);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> listByStatus(ModerationStatus status, Pageable pageable) {
        return reviews.findByModerationStatusAndDeletedAtIsNull(status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public long countByStatus(ModerationStatus status) {
        return reviews.countByModerationStatusAndDeletedAtIsNull(status);
    }

    @Transactional
    public ReviewResponse moderate(UUID moderatorId, UUID reviewId, String status) {
        Review review = reviews.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setModerationStatus(ModerationStatus.valueOf(status.trim().toUpperCase()));
        review.setModeratedByRefId(moderatorId);
        review.setModeratedAt(OffsetDateTime.now());
        reviews.save(review);
        return toResponse(review);
    }

    @Transactional
    public void delete(UUID userId, UUID reviewId) {
        Review review = reviews.findByIdAndUserRefIdAndDeletedAtIsNull(reviewId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        review.setDeletedAt(OffsetDateTime.now());
        reviews.save(review);
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getProductRefId(),
                review.getUserRefId(),
                review.getRating(),
                review.getComment(),
                review.getModerationStatus().name(),
                review.getCreatedAt());
    }
}
