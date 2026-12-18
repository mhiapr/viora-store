package ir.platform.iam.api;

import ir.platform.shared.kernel.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;

import java.util.UUID;

final class CurrentUser {

    private CurrentUser() {
    }

    static UUID id(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("Invalid authentication principal");
        }
    }
}
