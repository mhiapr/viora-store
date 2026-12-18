package ir.platform.notification.api;

import ir.platform.notification.application.TelegramService;
import ir.platform.notification.contracts.dto.TelegramLinkStartRequest;
import ir.platform.notification.contracts.dto.TelegramLinkStartResponse;
import ir.platform.notification.contracts.dto.TelegramLinkStatusResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/telegram")
public class TelegramController {

    private final TelegramService telegramService;

    public TelegramController(TelegramService telegramService) {
        this.telegramService = telegramService;
    }

    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> webhook(
            @RequestHeader(value = "X-Telegram-Bot-Api-Secret-Token", required = false) String secretToken,
            @RequestBody String updateJson) {
        if (!telegramService.isWebhookAuthorized(secretToken)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("ok", false));
        }
        telegramService.handleUpdate(updateJson);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping("/link/start")
    public ApiResponse<TelegramLinkStartResponse> startLink(@Valid @RequestBody TelegramLinkStartRequest request) {
        return ApiResponse.of(telegramService.startLink(request.phoneNumber()));
    }

    @GetMapping("/link/status")
    public ApiResponse<TelegramLinkStatusResponse> linkStatus(@RequestParam String phoneNumber) {
        return ApiResponse.of(new TelegramLinkStatusResponse(
                telegramService.isLinked(phoneNumber),
                telegramService.isConfigured()));
    }
}
