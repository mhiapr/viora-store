package ir.platform.ai.contracts.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record SummarizeReviewsRequest(@NotEmpty List<String> reviews) {
}
