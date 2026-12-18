package ir.platform.notification.infrastructure.persistence;

import ir.platform.notification.domain.model.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TelegramLinkJpaRepository extends JpaRepository<TelegramLink, UUID> {

    Optional<TelegramLink> findByPhoneNumberAndDeletedAtIsNull(String phoneNumber);

    Optional<TelegramLink> findByChatIdAndDeletedAtIsNull(Long chatId);

    List<TelegramLink> findByLinkCodeAndDeletedAtIsNull(String linkCode);

    List<TelegramLink> findByChatIdIsNotNullAndDeletedAtIsNull();

    long countByChatIdIsNotNullAndDeletedAtIsNull();
}
