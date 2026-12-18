package ir.platform.iam.contracts.port;

import java.util.UUID;

public interface UserContactPort {

    String phoneOf(UUID userId);
}
