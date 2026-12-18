package ir.platform.iam.contracts.dto;

import java.util.Set;
import java.util.UUID;

public record UserSummary(
        UUID id,
        String phoneNumber,
        String email,
        String displayName,
        String avatarUrl,
        String userType,
        String status,
        Set<String> roles
) {
}
