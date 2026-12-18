package ir.platform.wallet.api;

import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.wallet.application.WalletService;
import ir.platform.wallet.contracts.dto.WalletLedgerEntryResponse;
import ir.platform.wallet.contracts.dto.WalletOperationRequest;
import ir.platform.wallet.contracts.dto.WalletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public ApiResponse<WalletResponse> account(Authentication authentication) {
        return ApiResponse.of(walletService.getOrCreate(userId(authentication)));
    }

    @GetMapping("/statement")
    public ApiResponse<List<WalletLedgerEntryResponse>> statement(Authentication authentication) {
        return ApiResponse.of(walletService.statement(userId(authentication)));
    }

    @PostMapping("/credit")
    public ApiResponse<WalletLedgerEntryResponse> credit(Authentication authentication,
                                                         @Valid @RequestBody WalletOperationRequest request) {
        return ApiResponse.of(walletService.creditOperation(
                userId(authentication), request.amount(), request.referenceType(), request.referenceId()));
    }

    @PostMapping("/debit")
    public ApiResponse<WalletLedgerEntryResponse> debit(Authentication authentication,
                                                        @Valid @RequestBody WalletOperationRequest request) {
        return ApiResponse.of(walletService.debitOperation(
                userId(authentication), request.amount(), request.referenceType(), request.referenceId()));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
