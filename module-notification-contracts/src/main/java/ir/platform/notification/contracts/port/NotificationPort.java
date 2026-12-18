package ir.platform.notification.contracts.port;

import java.util.UUID;

public interface NotificationPort {

    void notifyUser(UUID userRefId, String templateCode);
}
