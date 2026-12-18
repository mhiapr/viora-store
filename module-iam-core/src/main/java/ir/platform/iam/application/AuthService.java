package ir.platform.iam.application;

import ir.platform.iam.contracts.dto.LoginRequest;
import ir.platform.iam.contracts.dto.OtpLoginRequest;
import ir.platform.iam.contracts.dto.RegisterRequest;
import ir.platform.iam.contracts.dto.TokenResponse;
import ir.platform.iam.domain.model.RefreshToken;
import ir.platform.iam.domain.model.Role;
import ir.platform.iam.domain.model.User;
import ir.platform.iam.domain.model.UserStatus;
import ir.platform.iam.domain.model.UserType;
import ir.platform.iam.infrastructure.persistence.RefreshTokenJpaRepository;
import ir.platform.iam.infrastructure.persistence.RoleJpaRepository;
import ir.platform.iam.infrastructure.persistence.UserJpaRepository;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final String DEFAULT_ROLE = "CUSTOMER";
    private static final long REFRESH_TOKEN_TTL_DAYS = 30;
    private static final long OTP_VALIDITY_MINUTES = 30;

    private final UserJpaRepository users;
    private final RoleJpaRepository roles;
    private final RefreshTokenJpaRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final boolean requireOtp;

    public AuthService(UserJpaRepository users,
                       RoleJpaRepository roles,
                       RefreshTokenJpaRepository refreshTokens,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       OtpService otpService,
                       @Value("${app.iam.require-otp:true}") boolean requireOtp) {
        this.users = users;
        this.roles = roles;
        this.refreshTokens = refreshTokens;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.requireOtp = requireOtp;
    }

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (requireOtp && !otpService.isVerifiedWithin(request.phoneNumber(), OTP_VALIDITY_MINUTES)) {
            throw new BusinessRuleViolationException(
                    "Phone number must be verified with OTP before registration",
                    "PHONE_NOT_VERIFIED");
        }
        if (users.existsByPhoneNumber(request.phoneNumber())) {
            throw new ConflictException("Phone number already registered", "PHONE_ALREADY_REGISTERED");
        }
        if (request.email() != null && !request.email().isBlank() && users.existsByEmail(request.email())) {
            throw new ConflictException("Email already registered", "EMAIL_ALREADY_REGISTERED");
        }

        User user = new User();
        user.setPhoneNumber(request.phoneNumber());
        user.setEmail(blankToNull(request.email()));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(blankToNull(request.displayName()));
        user.setUserType(parseUserType(request.userType()));
        user.setStatus(UserStatus.ACTIVE);
        user.getRoles().add(resolveRole(DEFAULT_ROLE));
        users.save(user);

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = users.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active");
        }
        if (user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse loginWithOtp(OtpLoginRequest request) {
        if (!otpService.verifyLogin(request.phoneNumber(), request.code()).verified()) {
            throw new UnauthorizedException("Invalid or expired OTP code");
        }
        User user = users.findByPhoneNumber(request.phoneNumber())
                .orElseThrow(() -> new UnauthorizedException("Account not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active");
        }
        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokens.findByTokenHash(hash(rawRefreshToken))
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }
        stored.setRevoked(true);
        refreshTokens.save(stored);

        User user = users.findById(stored.getUserId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active");
        }
        return issueTokens(user);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokens.findByTokenHash(hash(rawRefreshToken)).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokens.save(token);
        });
    }

    private TokenResponse issueTokens(User user) {
        Set<String> roleCodes = user.getRoles().stream()
                .map(Role::getCode)
                .collect(Collectors.toSet());
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getPhoneNumber(), roleCodes);

        String rawRefreshToken = UUID.randomUUID().toString() + UUID.randomUUID();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(user.getId());
        refreshToken.setTokenHash(hash(rawRefreshToken));
        refreshToken.setExpiresAt(OffsetDateTime.now().plusDays(REFRESH_TOKEN_TTL_DAYS));
        refreshToken.setRevoked(false);
        refreshTokens.save(refreshToken);

        return new TokenResponse(
                accessToken,
                rawRefreshToken,
                jwtService.getAccessTokenTtlSeconds(),
                IamMapper.toSummary(user));
    }

    private Role resolveRole(String code) {
        return roles.findByCode(code).orElseGet(() -> {
            Role role = new Role();
            role.setCode(code);
            role.setName(code);
            return roles.save(role);
        });
    }

    private static UserType parseUserType(String value) {
        if (value == null || value.isBlank()) {
            return UserType.B2C;
        }
        try {
            return UserType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return UserType.B2C;
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
