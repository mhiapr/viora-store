package ir.platform.returns.contracts.port;

import ir.platform.returns.contracts.dto.ReturnItemRequest;

import java.util.List;
import java.util.UUID;

public interface ReturnsPort {

    UUID requestReturn(UUID userRefId, UUID orderRefId, UUID subOrderRefId, String reason,
                       List<ReturnItemRequest> items);
}
