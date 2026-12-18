package ir.platform.iam.contracts.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expiresIn,
        UserSummary user
) {
}
