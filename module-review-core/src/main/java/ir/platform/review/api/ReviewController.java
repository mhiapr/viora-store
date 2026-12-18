package ir.platform.review.api;

import ir.platform.review.application.ReviewService;
import ir.platform.review.contracts.dto.CreateReviewRequest;
import ir.platform.review.contracts.dto.ModerationRequest;
import ir.platform.review.contracts.dto.ReviewResponse;
import ir.platform.review.contracts.dto.ReviewSummary;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.shared.kernel.web.PageRequestParams;
import ir.platform.shared.kernel.web.PagedResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/product/{productRefId}")
    public PagedResponse<ReviewResponse> list(@PathVariable UUID productRefId,
                                              @ModelAttribute PageRequestParams params) {
        return PagedResponse.of(reviewService.listApproved(
                productRefId, params.toSpringPageable("createdAt", Sort.Direction.DESC)));
    }

    @GetMapping("/product/{productRefId}/summary")
    public ApiResponse<ReviewSummary> summary(@PathVariable UUID productRefId) {
        return ApiResponse.of(reviewService.summarize(productRefId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReviewResponse> create(Authentication authentication,
                                              @Valid @RequestBody CreateReviewRequest request) {
        return ApiResponse.of(reviewService.create(userId(authentication), request));
    }

    @PostMapping("/{reviewId}/moderate")
    public ApiResponse<ReviewResponse> moderate(Authentication authentication,
                                                @PathVariable UUID reviewId,
                                                @Valid @RequestBody ModerationRequest request) {
        return ApiResponse.of(reviewService.moderate(userId(authentication), reviewId, request.status()));
    }

    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication, @PathVariable UUID reviewId) {
        reviewService.delete(userId(authentication), reviewId);
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
