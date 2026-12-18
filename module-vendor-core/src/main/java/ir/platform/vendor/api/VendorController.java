package ir.platform.vendor.api;

import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import ir.platform.vendor.application.VendorService;
import ir.platform.vendor.contracts.dto.CommissionOverrideRequest;
import ir.platform.vendor.contracts.dto.CommissionOverrideResponse;
import ir.platform.vendor.contracts.dto.CommissionRateResponse;
import ir.platform.vendor.contracts.dto.CreatePayoutRequest;
import ir.platform.vendor.contracts.dto.CreateVendorRequest;
import ir.platform.vendor.contracts.dto.LedgerEntryResponse;
import ir.platform.vendor.contracts.dto.PayoutResponse;
import ir.platform.vendor.contracts.dto.UpdateCommissionRequest;
import ir.platform.vendor.contracts.dto.UpdateVendorStatusRequest;
import ir.platform.vendor.contracts.dto.VendorResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/vendors")
public class VendorController {

    private final VendorService vendorService;

    public VendorController(VendorService vendorService) {
        this.vendorService = vendorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<VendorResponse> register(Authentication authentication,
                                                @Valid @RequestBody CreateVendorRequest request) {
        return ApiResponse.of(vendorService.register(userId(authentication), request));
    }

    @GetMapping
    public ApiResponse<List<VendorResponse>> list() {
        return ApiResponse.of(vendorService.list());
    }

    @GetMapping("/me")
    public ApiResponse<VendorResponse> me(Authentication authentication) {
        return ApiResponse.of(vendorService.getByOwner(userId(authentication)));
    }

    @GetMapping("/{vendorId}")
    public ApiResponse<VendorResponse> get(@PathVariable UUID vendorId) {
        return ApiResponse.of(vendorService.get(vendorId));
    }

    @PatchMapping("/{vendorId}/status")
    public ApiResponse<VendorResponse> updateStatus(@PathVariable UUID vendorId,
                                                    @Valid @RequestBody UpdateVendorStatusRequest request) {
        return ApiResponse.of(vendorService.updateStatus(vendorId, request.status()));
    }

    @PutMapping("/{vendorId}/commission")
    public ApiResponse<VendorResponse> updateCommission(@PathVariable UUID vendorId,
                                                        @Valid @RequestBody UpdateCommissionRequest request) {
        return ApiResponse.of(vendorService.updateDefaultCommission(vendorId, request.defaultCommissionRate()));
    }

    @PutMapping("/{vendorId}/commission-overrides")
    public ApiResponse<CommissionOverrideResponse> upsertOverride(
            @PathVariable UUID vendorId,
            @Valid @RequestBody CommissionOverrideRequest request) {
        return ApiResponse.of(vendorService.upsertOverride(vendorId, request));
    }

    @GetMapping("/{vendorId}/commission-overrides")
    public ApiResponse<List<CommissionOverrideResponse>> listOverrides(@PathVariable UUID vendorId) {
        return ApiResponse.of(vendorService.listOverrides(vendorId));
    }

    @GetMapping("/{vendorId}/commission-rate")
    public ApiResponse<CommissionRateResponse> commissionRate(@PathVariable UUID vendorId,
                                                              @RequestParam(required = false) UUID categoryRefId) {
        return ApiResponse.of(vendorService.resolveRate(vendorId, categoryRefId));
    }

    @GetMapping("/{vendorId}/ledger")
    public ApiResponse<List<LedgerEntryResponse>> ledger(@PathVariable UUID vendorId) {
        return ApiResponse.of(vendorService.listLedger(vendorId));
    }

    @PostMapping("/{vendorId}/payouts")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PayoutResponse> createPayout(@PathVariable UUID vendorId,
                                                    @Valid @RequestBody CreatePayoutRequest request) {
        return ApiResponse.of(vendorService.createPayout(vendorId, request));
    }

    @GetMapping("/{vendorId}/payouts")
    public ApiResponse<List<PayoutResponse>> listPayouts(@PathVariable UUID vendorId) {
        return ApiResponse.of(vendorService.listPayouts(vendorId));
    }

    @PostMapping("/{vendorId}/payouts/{payoutId}/complete")
    public ApiResponse<PayoutResponse> completePayout(@PathVariable UUID vendorId,
                                                      @PathVariable UUID payoutId) {
        return ApiResponse.of(vendorService.completePayout(vendorId, payoutId));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
