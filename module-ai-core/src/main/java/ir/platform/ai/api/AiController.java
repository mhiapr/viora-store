package ir.platform.ai.api;

import ir.platform.ai.application.AiService;
import ir.platform.ai.contracts.dto.AdContentRequest;
import ir.platform.ai.contracts.dto.AdContentResponse;
import ir.platform.ai.contracts.dto.AiStatusResponse;
import ir.platform.ai.contracts.dto.ChatRequest;
import ir.platform.ai.contracts.dto.ChatResponse;
import ir.platform.ai.contracts.dto.GenerateDescriptionRequest;
import ir.platform.ai.contracts.dto.OutfitRequest;
import ir.platform.ai.contracts.dto.OutfitResponse;
import ir.platform.ai.contracts.dto.ProductSearchRequest;
import ir.platform.ai.contracts.dto.ProductSearchResponse;
import ir.platform.ai.contracts.dto.RecommendRequest;
import ir.platform.ai.contracts.dto.RecommendResponse;
import ir.platform.ai.contracts.dto.SimilarProductsRequest;
import ir.platform.ai.contracts.dto.SimilarProductsResponse;
import ir.platform.ai.contracts.dto.SizeSuggestionRequest;
import ir.platform.ai.contracts.dto.SizeSuggestionResponse;
import ir.platform.ai.contracts.dto.SummarizeReviewsRequest;
import ir.platform.ai.contracts.dto.TextResponse;
import ir.platform.ai.contracts.dto.TryOnRequest;
import ir.platform.ai.contracts.dto.TryOnResponse;
import ir.platform.ai.contracts.dto.StyleSetRequest;
import ir.platform.ai.contracts.dto.StyleSetResponse;
import ir.platform.ai.contracts.dto.WeatherOutfitRequest;
import ir.platform.ai.contracts.dto.WeatherOutfitResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/description")
    public ApiResponse<TextResponse> description(@Valid @RequestBody GenerateDescriptionRequest request) {
        return ApiResponse.of(aiService.generateDescription(request));
    }

    @GetMapping("/status")
    public ApiResponse<AiStatusResponse> status() {
        return ApiResponse.of(aiService.status());
    }

    @PostMapping("/reviews/summary")
    public ApiResponse<TextResponse> summarize(@Valid @RequestBody SummarizeReviewsRequest request) {
        return ApiResponse.of(aiService.summarizeReviews(request));
    }

    @PostMapping("/recommend")
    public ApiResponse<RecommendResponse> recommend(@RequestBody RecommendRequest request) {
        return ApiResponse.of(aiService.recommend(request));
    }

    @PostMapping("/size")
    public ApiResponse<SizeSuggestionResponse> size(@RequestBody SizeSuggestionRequest request) {
        return ApiResponse.of(aiService.suggestSize(request));
    }

    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(@RequestBody ChatRequest request) {
        return ApiResponse.of(aiService.chat(request));
    }

    @PostMapping("/outfit")
    public ApiResponse<OutfitResponse> outfit(@RequestBody OutfitRequest request) {
        return ApiResponse.of(aiService.suggestOutfit(request));
    }

    @PostMapping("/ad-content")
    public ApiResponse<AdContentResponse> adContent(@RequestBody AdContentRequest request) {
        return ApiResponse.of(aiService.generateAdContent(request));
    }

    @PostMapping("/similar")
    public ApiResponse<SimilarProductsResponse> similar(@RequestBody SimilarProductsRequest request) {
        return ApiResponse.of(aiService.similarProducts(request));
    }

    @PostMapping("/try-on")
    public ApiResponse<TryOnResponse> tryOn(@Valid @RequestBody TryOnRequest request) {
        return ApiResponse.of(aiService.tryOn(request));
    }

    @PostMapping("/style-set")
    public ApiResponse<StyleSetResponse> styleSet(@RequestBody StyleSetRequest request) {
        return ApiResponse.of(aiService.styleSet(request));
    }

    @PostMapping("/weather-outfit")
    public ApiResponse<WeatherOutfitResponse> weatherOutfit(@RequestBody WeatherOutfitRequest request) {
        return ApiResponse.of(aiService.weatherOutfit(request));
    }

    @PostMapping("/search")
    public ApiResponse<ProductSearchResponse> search(@RequestBody ProductSearchRequest request) {
        return ApiResponse.of(aiService.searchProducts(request));
    }
}
