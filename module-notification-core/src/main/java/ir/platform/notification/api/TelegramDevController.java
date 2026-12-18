package ir.platform.notification.api;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.notification.application.TelegramService;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/telegram/dev")
public class TelegramDevController {

    private final TelegramService telegramService;

    public TelegramDevController(TelegramService telegramService) {
        this.telegramService = telegramService;
    }

    @PostMapping("/start")
    public ApiResponse<Map<String, Object>> start(@RequestBody Map<String, String> body,
                                                  HttpServletRequest request) {
        if (!isAllowed(request)) {
            return ApiResponse.of(Map.of("ok", false, "message", Messages.get("telegram.dev.forbidden")));
        }
        return ApiResponse.of(telegramService.devStart(body.get("code")));
    }

    @PostMapping("/contact")
    public ApiResponse<Map<String, Object>> contact(@RequestBody Map<String, String> body,
                                                    HttpServletRequest request) {
        if (!isAllowed(request)) {
            return ApiResponse.of(Map.of("ok", false, "message", Messages.get("telegram.dev.forbidden")));
        }
        return ApiResponse.of(telegramService.devContact(body.get("code"), body.get("phoneNumber")));
    }

    private boolean isAllowed(HttpServletRequest request) {
        if (!telegramService.isDevMode()) {
            return false;
        }
        String remote = request.getRemoteAddr();
        return "127.0.0.1".equals(remote) || "0:0:0:0:0:0:0:1".equals(remote) || "::1".equals(remote);
    }
}
