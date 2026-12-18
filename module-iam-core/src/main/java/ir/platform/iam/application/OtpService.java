package ir.platform.iam.application;

import ir.platform.shared.kernel.i18n.Messages;

import ir.platform.iam.contracts.dto.OtpRequestResponse;
import ir.platform.iam.contracts.dto.OtpVerifyResponse;
import ir.platform.iam.domain.model.OtpCode;
import ir.platform.iam.infrastructure.persistence.OtpCodeJpaRepository;
import ir.platform.notification.contracts.port.TelegramPort;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OtpService {

    private static final String PURPOSE_REGISTER = "REGISTER";
    private static final String PURPOSE_LOGIN = "LOGIN";
    private static final int CODE_TTL_SECONDS = 120;
    private static final int MAX_VERIFY_ATTEMPTS = 5;
    private static final long VERIFY_WINDOW_SECONDS = 600;
    private static final long REQUEST_COOLDOWN_SECONDS = 60;

    private final OtpCodeJpaRepository otpCodes;
    private final SmsSender smsSender;
    private final TelegramPort telegramPort;
    private final SecureRandom random = new SecureRandom();
    private final boolean exposeDevCode;
    private final Map<String, Deque<OffsetDateTime>> failedAttempts = new ConcurrentHashMap<>();
    private final Map<String, OffsetDateTime> lastRequestAt = new ConcurrentHashMap<>();

    public OtpService(OtpCodeJpaRepository otpCodes,
                      SmsSender smsSender,
                      TelegramPort telegramPort,
                      @Value("${app.iam.expose-otp-code:false}") boolean exposeDevCode) {
        this.otpCodes = otpCodes;
        this.smsSender = smsSender;
        this.telegramPort = telegramPort;
        this.exposeDevCode = exposeDevCode;
    }

    @Transactional
    public OtpRequestResponse request(String phoneNumber) {
        return requestInternal(phoneNumber, PURPOSE_REGISTER);
    }

    @Transactional
    public OtpRequestResponse requestLogin(String phoneNumber) {
        return requestInternal(phoneNumber, PURPOSE_LOGIN);
    }

    private OtpRequestResponse requestInternal(String phoneNumber, String purpose) {
        String rateKey = phoneNumber + ":" + purpose;
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime previous = lastRequestAt.get(rateKey);
        if (previous != null && previous.plusSeconds(REQUEST_COOLDOWN_SECONDS).isAfter(now)) {
            throw new BusinessRuleViolationException(
                    "OTP request is too frequent; please wait before requesting again",
                    "OTP_RATE_LIMITED");
        }
        lastRequestAt.put(rateKey, now);
        for (OtpCode existing : otpCodes.findByPhoneNumberAndPurposeAndConsumedFalseOrderByCreatedAtDesc(
                phoneNumber, purpose)) {
            existing.setConsumed(true);
            otpCodes.save(existing);
        }

        String code = String.format("%05d", random.nextInt(100000));
        OtpCode otpCode = new OtpCode();
        otpCode.setPhoneNumber(phoneNumber);
        otpCode.setCode(code);
        otpCode.setPurpose(purpose);
        otpCode.setExpiresAt(OffsetDateTime.now().plusSeconds(CODE_TTL_SECONDS));
        otpCode.setConsumed(false);
        otpCodes.save(otpCode);

        String message = Messages.get("otp.message", code);
        boolean sent = false;
        String channel = "SMS";
        if (telegramPort.isLinked(phoneNumber)) {
            sent = telegramPort.sendToPhone(phoneNumber, message);
            if (sent) {
                channel = "TELEGRAM";
            }
        }
        if (!sent) {
            sent = smsSender.send(phoneNumber, message);
            channel = "SMS";
        }
        String devCode = exposeDevCode ? code : null;
        return new OtpRequestResponse(sent, devCode, CODE_TTL_SECONDS, channel);
    }

    @Transactional
    public OtpVerifyResponse verify(String phoneNumber, String code) {
        return verifyInternal(phoneNumber, code, PURPOSE_REGISTER);
    }

    @Transactional
    public OtpVerifyResponse verifyLogin(String phoneNumber, String code) {
        return verifyInternal(phoneNumber, code, PURPOSE_LOGIN);
    }

    private OtpVerifyResponse verifyInternal(String phoneNumber, String code, String purpose) {
        if (code == null || code.isBlank()) {
            return new OtpVerifyResponse(false);
        }
        String attemptKey = phoneNumber + ":" + purpose;
        OffsetDateTime now = OffsetDateTime.now();
        Deque<OffsetDateTime> attempts = failedAttempts.computeIfAbsent(attemptKey, key -> new ArrayDeque<>());
        synchronized (attempts) {
            while (!attempts.isEmpty() && attempts.peekFirst().plusSeconds(VERIFY_WINDOW_SECONDS).isBefore(now)) {
                attempts.pollFirst();
            }
            if (attempts.size() >= MAX_VERIFY_ATTEMPTS) {
                return new OtpVerifyResponse(false);
            }
        }
        boolean matched = otpCodes
                .findByPhoneNumberAndPurposeAndConsumedFalseOrderByCreatedAtDesc(phoneNumber, purpose)
                .stream()
                .filter(otp -> otp.getExpiresAt().isAfter(now))
                .anyMatch(otp -> otp.getCode().equals(code.trim()));
        if (!matched) {
            synchronized (attempts) {
                attempts.addLast(now);
            }
            return new OtpVerifyResponse(false);
        }
        synchronized (attempts) {
            attempts.clear();
        }
        for (OtpCode otp : otpCodes.findByPhoneNumberAndPurposeAndConsumedFalseOrderByCreatedAtDesc(
                phoneNumber, purpose)) {
            if (otp.getCode().equals(code.trim())) {
                otp.setConsumed(true);
                otp.setVerifiedAt(OffsetDateTime.now());
                otpCodes.save(otp);
            }
        }
        return new OtpVerifyResponse(true);
    }

    @Transactional(readOnly = true)
    public boolean isVerifiedWithin(String phoneNumber, long minutes) {
        return otpCodes.existsByPhoneNumberAndPurposeAndVerifiedAtAfter(
                phoneNumber, PURPOSE_REGISTER, OffsetDateTime.now().minusMinutes(minutes));
    }
}
