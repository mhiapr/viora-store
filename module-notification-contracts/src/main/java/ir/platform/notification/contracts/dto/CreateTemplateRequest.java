package ir.platform.notification.contracts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTemplateRequest(
        @NotBlank @Size(max = 100) String code,
        @NotBlank String channel,
        @Size(max = 300) String subject,
        @NotBlank String bodyTemplate
) {
}
