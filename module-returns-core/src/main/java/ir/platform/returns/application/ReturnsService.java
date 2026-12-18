package ir.platform.returns.application;

import ir.platform.returns.contracts.dto.CreateReturnRequest;
import ir.platform.returns.contracts.dto.QualityCheckItemRequest;
import ir.platform.returns.contracts.dto.ReturnItemRequest;
import ir.platform.returns.contracts.dto.ReturnItemResponse;
import ir.platform.returns.contracts.dto.ReturnRequestResponse;
import ir.platform.returns.contracts.port.ReturnsPort;
import ir.platform.returns.domain.model.QualityCheckResult;
import ir.platform.returns.domain.model.RefundMethod;
import ir.platform.returns.domain.model.ReturnItem;
import ir.platform.returns.domain.model.ReturnRequest;
import ir.platform.returns.domain.model.ReturnStatus;
import ir.platform.returns.infrastructure.persistence.ReturnRequestJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ReturnsService implements ReturnsPort {

    private final ReturnRequestJpaRepository returnRequests;

    public ReturnsService(ReturnRequestJpaRepository returnRequests) {
        this.returnRequests = returnRequests;
    }

    @Transactional
    public ReturnRequestResponse create(UUID userRefId, CreateReturnRequest request) {
        ReturnRequest returnRequest = new ReturnRequest();
        returnRequest.setUserRefId(userRefId);
        returnRequest.setOrderRefId(request.orderRefId());
        returnRequest.setSubOrderRefId(request.subOrderRefId());
        returnRequest.setReason(request.reason().trim());
        returnRequest.setStatus(ReturnStatus.PENDING_REVIEW);
        for (ReturnItemRequest itemRequest : request.items()) {
            ReturnItem item = new ReturnItem();
            item.setReturnRequest(returnRequest);
            item.setOrderItemRefId(itemRequest.orderItemRefId());
            item.setQuantity(itemRequest.quantity());
            returnRequest.getItems().add(item);
        }
        return toResponse(returnRequests.save(returnRequest));
    }

    @Transactional
    @Override
    public UUID requestReturn(UUID userRefId, UUID orderRefId, UUID subOrderRefId, String reason,
                              List<ReturnItemRequest> items) {
        return create(userRefId, new CreateReturnRequest(orderRefId, subOrderRefId, reason, items)).id();
    }

    @Transactional(readOnly = true)
    public List<ReturnRequestResponse> listMine(UUID userRefId) {
        return returnRequests.findByUserRefIdAndDeletedAtIsNullOrderByCreatedAtDesc(userRefId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReturnRequestResponse> list(String status) {
        List<ReturnRequest> results = status == null || status.isBlank()
                ? returnRequests.findAllByDeletedAtIsNullOrderByCreatedAtDesc()
                : returnRequests.findAllByStatusAndDeletedAtIsNullOrderByCreatedAtDesc(parseStatus(status));
        return results.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReturnRequestResponse get(UUID returnId) {
        return toResponse(requireReturn(returnId));
    }

    @Transactional
    public ReturnRequestResponse updateStatus(UUID returnId, String status) {
        ReturnRequest returnRequest = requireReturn(returnId);
        returnRequest.setStatus(parseStatus(status));
        return toResponse(returnRequests.save(returnRequest));
    }

    @Transactional
    public ReturnRequestResponse qualityCheck(UUID returnId, List<QualityCheckItemRequest> results) {
        ReturnRequest returnRequest = requireReturn(returnId);
        if (returnRequest.getStatus() != ReturnStatus.APPROVED
                && returnRequest.getStatus() != ReturnStatus.ITEM_RECEIVED) {
            throw new BusinessRuleViolationException("Quality check requires an approved or received return");
        }
        for (QualityCheckItemRequest result : results) {
            ReturnItem item = returnRequest.getItems().stream()
                    .filter(candidate -> candidate.getId().equals(result.returnItemId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Return item not found"));
            item.setQualityCheckResult(parseQualityResult(result.result()));
        }
        boolean allChecked = returnRequest.getItems().stream()
                .allMatch(item -> item.getQualityCheckResult() != null);
        if (allChecked) {
            returnRequest.setStatus(ReturnStatus.QUALITY_CHECKED);
        }
        return toResponse(returnRequests.save(returnRequest));
    }

    @Transactional
    public ReturnRequestResponse refund(UUID returnId, String refundMethod) {
        ReturnRequest returnRequest = requireReturn(returnId);
        if (returnRequest.getStatus() != ReturnStatus.QUALITY_CHECKED) {
            throw new BusinessRuleViolationException("Refund requires a completed quality check");
        }
        RefundMethod method;
        try {
            method = RefundMethod.valueOf(refundMethod.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown refund method: " + refundMethod);
        }
        returnRequest.setRefundMethod(method);
        returnRequest.setStatus(ReturnStatus.REFUNDED);
        return toResponse(returnRequests.save(returnRequest));
    }

    private ReturnRequest requireReturn(UUID returnId) {
        return returnRequests.findById(returnId)
                .filter(candidate -> candidate.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Return request not found"));
    }

    private ReturnStatus parseStatus(String status) {
        try {
            return ReturnStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown return status: " + status);
        }
    }

    private QualityCheckResult parseQualityResult(String result) {
        try {
            return QualityCheckResult.valueOf(result.trim().toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleViolationException("Unknown quality check result: " + result);
        }
    }

    private ReturnRequestResponse toResponse(ReturnRequest returnRequest) {
        List<ReturnItemResponse> items = returnRequest.getItems().stream()
                .map(item -> new ReturnItemResponse(
                        item.getId(),
                        item.getOrderItemRefId(),
                        item.getQuantity(),
                        item.getQualityCheckResult() == null ? null : item.getQualityCheckResult().name()))
                .toList();
        return new ReturnRequestResponse(
                returnRequest.getId(),
                returnRequest.getOrderRefId(),
                returnRequest.getSubOrderRefId(),
                returnRequest.getUserRefId(),
                returnRequest.getReason(),
                returnRequest.getStatus().name(),
                returnRequest.getRefundMethod() == null ? null : returnRequest.getRefundMethod().name(),
                items,
                returnRequest.getCreatedAt());
    }
}
