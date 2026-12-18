package ir.platform.iam.infrastructure.persistence;

import ir.platform.iam.domain.model.OtpCode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OtpCodeJpaRepository extends JpaRepository<OtpCode, UUID> {

    List<OtpCode> findByPhoneNumberAndPurposeAndConsumedFalseOrderByCreatedAtDesc(String phoneNumber, String purpose);

    boolean existsByPhoneNumberAndPurposeAndVerifiedAtAfter(String phoneNumber, String purpose, OffsetDateTime after);
}
