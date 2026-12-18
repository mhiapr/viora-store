package ir.platform.iam.application;

import ir.platform.iam.contracts.port.UserContactPort;
import ir.platform.iam.domain.model.User;
import ir.platform.iam.infrastructure.persistence.UserJpaRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class UserContactAdapter implements UserContactPort {

    private final UserJpaRepository users;

    public UserContactAdapter(UserJpaRepository users) {
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public String phoneOf(UUID userId) {
        if (userId == null) {
            return null;
        }
        return users.findById(userId).map(User::getPhoneNumber).orElse(null);
    }
}
