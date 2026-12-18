package ir.platform.notification.infrastructure.persistence;

import ir.platform.notification.domain.model.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationTemplateJpaRepository extends JpaRepository<NotificationTemplate, UUID> {

    Optional<NotificationTemplate> findByCodeAndDeletedAtIsNull(String code);

    List<NotificationTemplate> findAllByDeletedAtIsNullOrderByCodeAsc();

    boolean existsByCodeAndDeletedAtIsNull(String code);
}
