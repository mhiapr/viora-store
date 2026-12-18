package ir.platform.notification.api;

import ir.platform.notification.application.NotificationService;
import ir.platform.notification.contracts.dto.CreateTemplateRequest;
import ir.platform.notification.contracts.dto.NotificationLogResponse;
import ir.platform.notification.contracts.dto.SendNotificationRequest;
import ir.platform.notification.contracts.dto.TemplateResponse;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/templates")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TemplateResponse> createTemplate(@Valid @RequestBody CreateTemplateRequest request) {
        return ApiResponse.of(notificationService.createTemplate(request));
    }

    @GetMapping("/templates")
    public ApiResponse<List<TemplateResponse>> listTemplates() {
        return ApiResponse.of(notificationService.listTemplates());
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<NotificationLogResponse> send(Authentication authentication,
                                                     @Valid @RequestBody SendNotificationRequest request) {
        return ApiResponse.of(notificationService.send(userId(authentication), request.templateCode()));
    }

    @GetMapping("/me")
    public ApiResponse<List<NotificationLogResponse>> history(Authentication authentication) {
        return ApiResponse.of(notificationService.history(userId(authentication)));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
