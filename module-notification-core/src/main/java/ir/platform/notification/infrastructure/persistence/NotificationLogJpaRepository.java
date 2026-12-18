package ir.platform.notification.infrastructure.persistence;

import ir.platform.notification.domain.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface NotificationLogJpaRepository extends JpaRepository<NotificationLog, UUID> {

    List<NotificationLog> findByUserRefIdOrderBySentAtDesc(UUID userRefId);
}
