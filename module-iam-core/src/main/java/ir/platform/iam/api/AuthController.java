package ir.platform.iam.api;

import ir.platform.iam.application.AuthService;
import ir.platform.iam.application.OtpService;
import ir.platform.iam.contracts.dto.LoginRequest;
import ir.platform.iam.contracts.dto.OtpRequestRequest;
import ir.platform.iam.contracts.dto.OtpRequestResponse;
import ir.platform.iam.contracts.dto.OtpLoginRequest;
import ir.platform.iam.contracts.dto.OtpVerifyRequest;
import ir.platform.iam.contracts.dto.OtpVerifyResponse;
import ir.platform.iam.contracts.dto.RefreshTokenRequest;
import ir.platform.iam.contracts.dto.RegisterRequest;
import ir.platform.iam.contracts.dto.TokenResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;

    public AuthController(AuthService authService, OtpService otpService) {
        this.authService = authService;
        this.otpService = otpService;
    }

    @PostMapping("/otp/request")
    public ApiResponse<OtpRequestResponse> requestOtp(@Valid @RequestBody OtpRequestRequest request) {
        return ApiResponse.of(otpService.request(request.phoneNumber()));
    }

    @PostMapping("/otp/verify")
    public ApiResponse<OtpVerifyResponse> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        return ApiResponse.of(otpService.verify(request.phoneNumber(), request.code()));
    }

    @PostMapping("/otp/login/request")
    public ApiResponse<OtpRequestResponse> requestLoginOtp(@Valid @RequestBody OtpRequestRequest request) {
        return ApiResponse.of(otpService.requestLogin(request.phoneNumber()));
    }

    @PostMapping("/otp/login")
    public ApiResponse<TokenResponse> loginWithOtp(@Valid @RequestBody OtpLoginRequest request) {
        return ApiResponse.of(authService.loginWithOtp(request));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TokenResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.of(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.of(authService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.of(authService.refresh(request.refreshToken()));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
    }
}
