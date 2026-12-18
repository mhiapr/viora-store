package ir.platform.search.api;

import ir.platform.search.application.SearchService;
import ir.platform.search.contracts.dto.SearchResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/products")
    public ApiResponse<SearchResponse> products(@RequestParam(required = false) String q,
                                                @RequestParam(required = false) UUID categoryId,
                                                @RequestParam(required = false) UUID brandId,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.of(searchService.searchProducts(q, categoryId, brandId, page, size));
    }
}
