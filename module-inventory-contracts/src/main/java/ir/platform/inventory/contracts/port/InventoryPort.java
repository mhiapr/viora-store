package ir.platform.inventory.contracts.port;

import ir.platform.inventory.contracts.dto.StockReservationResponse;

import java.util.UUID;

public interface InventoryPort {

    StockReservationResponse reserve(String sku, int quantity, UUID cartItemRefId);

    void release(UUID reservationId);

    void consume(UUID reservationId);

    void releaseByReference(UUID referenceId);

    void consumeByReference(UUID referenceId);

    int available(String sku);

    boolean isTracked(String sku);

    boolean lowStock(String sku);
}
