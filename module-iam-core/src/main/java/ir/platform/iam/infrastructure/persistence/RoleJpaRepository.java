package ir.platform.iam.infrastructure.persistence;

import ir.platform.iam.domain.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleJpaRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByCode(String code);
}
