package ir.platform.payment.application;

import ir.platform.order.application.OrderService;
import ir.platform.payment.contracts.dto.InitiatePaymentRequest;
import ir.platform.payment.contracts.dto.PaymentCallbackRequest;
import ir.platform.payment.contracts.dto.PaymentResponse;
import ir.platform.payment.domain.model.PaymentTransaction;
import ir.platform.payment.infrastructure.persistence.PaymentTransactionJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private static final String DEFAULT_GATEWAY = "BEHPARDAKHT_MELLAT";

    private final PaymentTransactionJpaRepository transactions;
    private final OrderService orderService;

    public PaymentService(PaymentTransactionJpaRepository transactions, OrderService orderService) {
        this.transactions = transactions;
        this.orderService = orderService;
    }

    @Transactional
    public PaymentResponse initiate(InitiatePaymentRequest request) {
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setOrderRefId(request.orderRefId());
        transaction.setGatewayType(
                request.gatewayType() == null || request.gatewayType().isBlank()
                        ? DEFAULT_GATEWAY
                        : request.gatewayType().toUpperCase());
        transaction.setAmount(request.amount());
        transaction.setCurrency(
                request.currency() == null || request.currency().isBlank()
                        ? "IRR"
                        : request.currency().toUpperCase());
        transaction.setPaymentStatus("INITIATED");
        transactions.save(transaction);
        return toResponse(transaction);
    }

    @Transactional
    public PaymentResponse callback(PaymentCallbackRequest request) {
        PaymentTransaction transaction = transactions.findById(request.transactionId())
                .orElseThrow(() -> new ResourceNotFoundException("Payment transaction not found"));
        if ("SUCCEEDED".equals(transaction.getPaymentStatus())) {
            return toResponse(transaction);
        }
        if (request.gatewayReferenceId() != null) {
            transaction.setGatewayReferenceId(request.gatewayReferenceId());
        }
        if (request.success()) {
            transaction.setPaymentStatus("SUCCEEDED");
            transactions.save(transaction);
            orderService.markPaid(transaction.getOrderRefId());
        } else {
            transaction.setPaymentStatus("FAILED");
            transactions.save(transaction);
        }
        return toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> listByOrder(UUID orderRefId) {
        return transactions.findByOrderRefIdOrderByCreatedAtDesc(orderRefId).stream()
                .map(this::toResponse)
                .toList();
    }

    private PaymentResponse toResponse(PaymentTransaction transaction) {
        return new PaymentResponse(
                transaction.getId(),
                transaction.getOrderRefId(),
                transaction.getGatewayType(),
                transaction.getGatewayReferenceId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getPaymentStatus());
    }
}
