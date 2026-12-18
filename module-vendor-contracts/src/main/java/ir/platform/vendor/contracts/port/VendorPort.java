package ir.platform.vendor.contracts.port;

import java.math.BigDecimal;
import java.util.UUID;

public interface VendorPort {

    BigDecimal commissionRate(UUID vendorId, UUID categoryRefId);

    void recordCommission(UUID vendorId, UUID subOrderRefId, BigDecimal amount, String currency);
}
