package ir.platform.notification.api;

import ir.platform.notification.application.TelegramService;
import ir.platform.notification.contracts.dto.TelegramBroadcastRequest;
import ir.platform.notification.contracts.dto.TelegramBroadcastResponse;
import ir.platform.notification.contracts.dto.TelegramStatusResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/telegram")
public class TelegramAdminController {

    private final TelegramService telegramService;

    public TelegramAdminController(TelegramService telegramService) {
        this.telegramService = telegramService;
    }

    @PostMapping("/broadcast")
    public ApiResponse<TelegramBroadcastResponse> broadcast(@Valid @RequestBody TelegramBroadcastRequest request) {
        int total = telegramService.linkedCount();
        int sent = telegramService.broadcast(request.message());
        return ApiResponse.of(new TelegramBroadcastResponse(sent, total));
    }

    @GetMapping("/status")
    public ApiResponse<TelegramStatusResponse> status() {
        return ApiResponse.of(new TelegramStatusResponse(
                telegramService.isConfigured(),
                telegramService.getBotUsername(),
                telegramService.linkedCount()));
    }
}
