package ir.platform.notification.contracts.dto;

import java.util.UUID;

public record TemplateResponse(
        UUID id,
        String code,
        String channel,
        String subject,
        String bodyTemplate
) {
}
