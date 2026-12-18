package ir.platform.iam.application;

public interface SmsSender {

    boolean isConfigured();

    boolean send(String phoneNumber, String message);
}
