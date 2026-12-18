package ir.platform.returns.infrastructure.persistence;

import ir.platform.returns.domain.model.ReturnRequest;
import ir.platform.returns.domain.model.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReturnRequestJpaRepository extends JpaRepository<ReturnRequest, UUID> {

    List<ReturnRequest> findAllByDeletedAtIsNullOrderByCreatedAtDesc();

    List<ReturnRequest> findAllByStatusAndDeletedAtIsNullOrderByCreatedAtDesc(ReturnStatus status);

    List<ReturnRequest> findByUserRefIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID userRefId);
}
