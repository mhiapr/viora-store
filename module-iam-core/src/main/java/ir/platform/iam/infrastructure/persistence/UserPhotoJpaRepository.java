package ir.platform.iam.infrastructure.persistence;

import ir.platform.iam.domain.model.UserPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserPhotoJpaRepository extends JpaRepository<UserPhoto, UUID> {

    List<UserPhoto> findByUserIdOrderByCreatedAtDesc(UUID userId);

    long countByUserId(UUID userId);
}
