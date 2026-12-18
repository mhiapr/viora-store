package ir.platform.iam.contracts.dto;

public record OtpRequestResponse(boolean sent, String devCode, long expiresInSeconds, String channel) {
}
