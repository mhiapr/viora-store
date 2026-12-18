package ir.platform.bootstrap.integration;

import ir.platform.admin.application.AdminService;
import ir.platform.admin.contracts.dto.AdminDashboardResponse;
import ir.platform.catalog.application.CatalogService;
import ir.platform.catalog.contracts.dto.ProductDetail;
import ir.platform.catalog.contracts.dto.ProductSummary;
import ir.platform.inventory.application.InventoryService;
import ir.platform.inventory.contracts.dto.StockItemResponse;
import ir.platform.notification.application.TelegramService;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/integrations/n8n")
public class N8nIntegrationController {

    private static final Logger log = LoggerFactory.getLogger(N8nIntegrationController.class);

    private final AdminService adminService;
    private final InventoryService inventoryService;
    private final CatalogService catalogService;
    private final TelegramService telegramService;
    private final String secret;

    public N8nIntegrationController(AdminService adminService,
                                    InventoryService inventoryService,
                                    CatalogService catalogService,
                                    TelegramService telegramService,
                                    @Value("${app.n8n.secret:}") String secret) {
        this.adminService = adminService;
        this.inventoryService = inventoryService;
        this.catalogService = catalogService;
        this.telegramService = telegramService;
        this.secret = secret == null ? "" : secret.trim();
    }

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardResponse> dashboard(
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        return ApiResponse.of(adminService.dashboard());
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<StockItemResponse>> lowStock(
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        return ApiResponse.of(inventoryService.listLowStockItems());
    }

    @GetMapping("/products")
    public ApiResponse<List<ProductSummary>> products(
            @RequestParam(defaultValue = "10") int limit,
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        int size = Math.min(Math.max(limit, 1), 50);
        return ApiResponse.of(catalogService.listProducts(null, null, null, PageRequest.of(0, size)).getContent());
    }

    @PostMapping("/products/{productId}/description")
    public ApiResponse<ProductDetail> updateDescription(
            @PathVariable UUID productId,
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        return ApiResponse.of(catalogService.updateDescription(productId, body.get("description")));
    }

    @PostMapping("/notify")
    public ApiResponse<Map<String, Object>> notify(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        String message = body.get("message");
        String target = body.getOrDefault("target", "broadcast");
        int sent = "admin".equalsIgnoreCase(target)
                ? (telegramService.sendToAdmin(message) ? 1 : 0)
                : telegramService.broadcast(message);
        return ApiResponse.of(Map.of("sent", sent));
    }

    @PostMapping("/report")
    public ApiResponse<Map<String, Object>> report(
            @RequestBody Map<String, String> body,
            @RequestHeader(value = "X-N8N-Secret", required = false) String provided) {
        requireSecret(provided);
        String message = body.getOrDefault("message", "");
        log.info("n8n report: {}", message);
        return ApiResponse.of(Map.of("accepted", true));
    }

    private void requireSecret(String provided) {
        if (secret.isBlank() || provided == null) {
            throw new UnauthorizedException("Invalid integration secret");
        }
        boolean matches = MessageDigest.isEqual(
                secret.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            throw new UnauthorizedException("Invalid integration secret");
        }
    }
}
