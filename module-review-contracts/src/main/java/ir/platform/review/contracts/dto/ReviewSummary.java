package ir.platform.review.contracts.dto;

import java.util.UUID;

public record ReviewSummary(UUID productRefId, double averageRating, long reviewCount) {
}
