package ir.platform.notification.application;

import ir.platform.notification.contracts.dto.CreateTemplateRequest;
import ir.platform.notification.contracts.dto.NotificationLogResponse;
import ir.platform.notification.contracts.dto.TemplateResponse;
import ir.platform.notification.contracts.port.NotificationPort;
import ir.platform.notification.domain.model.NotificationChannel;
import ir.platform.notification.domain.model.NotificationLog;
import ir.platform.notification.domain.model.NotificationStatus;
import ir.platform.notification.domain.model.NotificationTemplate;
import ir.platform.notification.infrastructure.persistence.NotificationLogJpaRepository;
import ir.platform.notification.infrastructure.persistence.NotificationTemplateJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService implements NotificationPort {

    private final NotificationTemplateJpaRepository templates;
    private final NotificationLogJpaRepository logs;

    public NotificationService(NotificationTemplateJpaRepository templates,
                               NotificationLogJpaRepository logs) {
        this.templates = templates;
        this.logs = logs;
    }

    @Transactional
    public TemplateResponse createTemplate(CreateTemplateRequest request) {
        String code = request.code().trim().toUpperCase();
        if (templates.existsByCodeAndDeletedAtIsNull(code)) {
            throw new ConflictException("Template code already exists: " + code);
        }
        NotificationTemplate template = new NotificationTemplate();
        template.setCode(code);
        template.setChannel(parseChannel(request.channel()));
        template.setSubject(request.subject());
        template.setBodyTemplate(request.bodyTemplate());
        return toResponse(templates.save(template));
    }

    @Transactional(readOnly = true)
    public List<TemplateResponse> listTemplates() {
        return templates.findAllByDeletedAtIsNullOrderByCodeAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NotificationLogResponse send(UUID userRefId, String templateCode) {
        NotificationTemplate template = templates.findByCodeAndDeletedAtIsNull(
                        templateCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Notification template not found"));
        NotificationLog log = new NotificationLog();
        log.setUserRefId(userRefId);
        log.setChannel(template.getChannel());
        log.setTemplateCode(template.getCode());
        log.setStatus(NotificationStatus.SENT);
        return toLogResponse(logs.save(log));
    }

    @Transactional
    @Override
    public void notifyUser(UUID userRefId, String templateCode) {
        send(userRefId, templateCode);
    }

    @Transactional(readOnly = true)
    public List<NotificationLogResponse> history(UUID userRefId) {
        return logs.findByUserRefIdOrderBySentAtDesc(userRefId).stream()
                .map(this::toLogResponse)
                .toList();
    }

    private NotificationChannel parseChannel(String channel) {
        try {
            return NotificationChannel.valueOf(channel.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown notification channel: " + channel);
        }
    }

    private TemplateResponse toResponse(NotificationTemplate template) {
        return new TemplateResponse(
                template.getId(),
                template.getCode(),
                template.getChannel().name(),
                template.getSubject(),
                template.getBodyTemplate());
    }

    private NotificationLogResponse toLogResponse(NotificationLog log) {
        return new NotificationLogResponse(
                log.getId(),
                log.getUserRefId(),
                log.getChannel().name(),
                log.getTemplateCode(),
                log.getStatus().name(),
                log.getSentAt());
    }
}
