package ir.platform.returns.api;

import ir.platform.returns.application.ReturnsService;
import ir.platform.returns.contracts.dto.CreateReturnRequest;
import ir.platform.returns.contracts.dto.QualityCheckRequest;
import ir.platform.returns.contracts.dto.RefundRequest;
import ir.platform.returns.contracts.dto.ReturnRequestResponse;
import ir.platform.returns.contracts.dto.UpdateReturnStatusRequest;
import ir.platform.shared.kernel.exception.UnauthorizedException;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/returns")
public class ReturnsController {

    private final ReturnsService returnsService;

    public ReturnsController(ReturnsService returnsService) {
        this.returnsService = returnsService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ReturnRequestResponse> create(Authentication authentication,
                                                     @Valid @RequestBody CreateReturnRequest request) {
        return ApiResponse.of(returnsService.create(userId(authentication), request));
    }

    @GetMapping("/me")
    public ApiResponse<List<ReturnRequestResponse>> mine(Authentication authentication) {
        return ApiResponse.of(returnsService.listMine(userId(authentication)));
    }

    @GetMapping
    public ApiResponse<List<ReturnRequestResponse>> list(@RequestParam(required = false) String status) {
        return ApiResponse.of(returnsService.list(status));
    }

    @GetMapping("/{returnId}")
    public ApiResponse<ReturnRequestResponse> get(@PathVariable UUID returnId) {
        return ApiResponse.of(returnsService.get(returnId));
    }

    @PatchMapping("/{returnId}/status")
    public ApiResponse<ReturnRequestResponse> updateStatus(@PathVariable UUID returnId,
                                                           @Valid @RequestBody UpdateReturnStatusRequest request) {
        return ApiResponse.of(returnsService.updateStatus(returnId, request.status()));
    }

    @PostMapping("/{returnId}/quality-check")
    public ApiResponse<ReturnRequestResponse> qualityCheck(@PathVariable UUID returnId,
                                                           @Valid @RequestBody QualityCheckRequest request) {
        return ApiResponse.of(returnsService.qualityCheck(returnId, request.items()));
    }

    @PostMapping("/{returnId}/refund")
    public ApiResponse<ReturnRequestResponse> refund(@PathVariable UUID returnId,
                                                     @Valid @RequestBody RefundRequest request) {
        return ApiResponse.of(returnsService.refund(returnId, request.refundMethod()));
    }

    private static UUID userId(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new UnauthorizedException("Authentication required");
        }
        return UUID.fromString(authentication.getName());
    }
}
