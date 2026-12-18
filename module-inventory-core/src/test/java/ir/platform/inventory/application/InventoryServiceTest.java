package ir.platform.inventory.application;

import ir.platform.inventory.contracts.dto.StockItemResponse;
import ir.platform.inventory.contracts.dto.StockReservationResponse;
import ir.platform.inventory.domain.model.ReservationStatus;
import ir.platform.inventory.domain.model.StockItem;
import ir.platform.inventory.domain.model.StockReservation;
import ir.platform.inventory.infrastructure.persistence.StockItemJpaRepository;
import ir.platform.inventory.infrastructure.persistence.StockReservationJpaRepository;
import ir.platform.inventory.infrastructure.persistence.WarehouseJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InventoryServiceTest {

    private WarehouseJpaRepository warehouses;
    private StockItemJpaRepository stockItems;
    private StockReservationJpaRepository reservations;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        warehouses = mock(WarehouseJpaRepository.class);
        stockItems = mock(StockItemJpaRepository.class);
        reservations = mock(StockReservationJpaRepository.class);
        service = new InventoryService(warehouses, stockItems, reservations);
        when(stockItems.save(any(StockItem.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reservations.save(any(StockReservation.class))).thenAnswer(invocation -> {
            StockReservation reservation = invocation.getArgument(0);
            TestEntityInitializer.initialize(reservation);
            return reservation;
        });
    }

    @Test
    void reserveIncrementsReservedQuantity() {
        StockItem item = stockItem("TSHIRT-BLK-M", 10, 0);
        when(stockItems.findBySkuAndDeletedAtIsNull("TSHIRT-BLK-M")).thenReturn(List.of(item));

        StockReservationResponse response = service.reserve("TSHIRT-BLK-M", 3, UUID.randomUUID());

        assertThat(item.getQuantityReserved()).isEqualTo(3);
        assertThat(item.availableQuantity()).isEqualTo(7);
        assertThat(response.quantity()).isEqualTo(3);
        assertThat(response.status()).isEqualTo(ReservationStatus.ACTIVE.name());
        assertThat(response.expiresAt()).isAfter(OffsetDateTime.now());
    }

    @Test
    void reserveRejectsInsufficientStock() {
        when(stockItems.findBySkuAndDeletedAtIsNull("LOW"))
                .thenReturn(List.of(stockItem("LOW", 2, 0)));

        assertThatThrownBy(() -> service.reserve("LOW", 5, null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("Insufficient stock");
    }

    @Test
    void reserveRejectsNonPositiveQuantity() {
        assertThatThrownBy(() -> service.reserve("ANY", 0, null))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("positive");
    }

    @Test
    void reserveRejectsOutOfRangeTtl() {
        assertThatThrownBy(() -> service.reserve("ANY", 1, null, 500))
                .isInstanceOf(BusinessRuleViolationException.class)
                .hasMessageContaining("TTL");
    }

    @Test
    void consumeByReferenceReducesOnHandAndReserved() {
        StockItem item = stockItem("SKU-1", 10, 2);
        StockReservation reservation = activeReservation(item, 2);
        UUID referenceId = UUID.randomUUID();
        when(reservations.findByCartItemRefIdOrderByCreatedAtDesc(referenceId))
                .thenReturn(List.of(reservation));

        service.consumeByReference(referenceId);

        assertThat(item.getQuantityOnHand()).isEqualTo(8);
        assertThat(item.getQuantityReserved()).isZero();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONSUMED);
    }

    @Test
    void releaseByReferenceRestoresAvailableStock() {
        StockItem item = stockItem("SKU-2", 10, 4);
        StockReservation reservation = activeReservation(item, 4);
        UUID referenceId = UUID.randomUUID();
        when(reservations.findByCartItemRefIdOrderByCreatedAtDesc(referenceId))
                .thenReturn(List.of(reservation));

        service.releaseByReference(referenceId);

        assertThat(item.getQuantityOnHand()).isEqualTo(10);
        assertThat(item.getQuantityReserved()).isZero();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.RELEASED);
    }

    @Test
    void releaseByReferenceIgnoresNullReference() {
        service.releaseByReference(null);

        verify(stockItems, never()).save(any(StockItem.class));
    }

    @Test
    void consumeByReferenceSkipsAlreadyResolvedReservation() {
        StockItem item = stockItem("SKU-3", 10, 0);
        StockReservation reservation = activeReservation(item, 2);
        reservation.consume();
        UUID referenceId = UUID.randomUUID();
        when(reservations.findByCartItemRefIdOrderByCreatedAtDesc(referenceId))
                .thenReturn(List.of(reservation));

        service.consumeByReference(referenceId);

        assertThat(item.getQuantityOnHand()).isEqualTo(10);
    }

    @Test
    void availableSumsAcrossWarehouses() {
        when(stockItems.findBySkuAndDeletedAtIsNull("SKU-4")).thenReturn(List.of(
                stockItem("SKU-4", 5, 1),
                stockItem("SKU-4", 3, 0)));

        assertThat(service.available("SKU-4")).isEqualTo(7);
    }

    @Test
    void expireOverdueReservationsReleasesStock() {
        StockItem item = stockItem("SKU-5", 6, 2);
        StockReservation reservation = activeReservation(item, 2);
        when(reservations.findByStatusAndExpiresAtBefore(any(ReservationStatus.class), any(OffsetDateTime.class)))
                .thenReturn(List.of(reservation));

        int expired = service.expireOverdueReservations();

        assertThat(expired).isEqualTo(1);
        assertThat(item.getQuantityReserved()).isZero();
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.EXPIRED);
    }

    @Test
    void adjustStockRejectsDroppingBelowReserved() {
        StockItem item = stockItem("SKU-6", 5, 3);
        when(stockItems.findByIdAndDeletedAtIsNull(item.getId()))
                .thenReturn(Optional.of(item));

        assertThatThrownBy(() -> service.adjustStock(item.getId(), -3))
                .isInstanceOf(BusinessRuleViolationException.class);
    }

    @Test
    void createStockItemRejectsDuplicateSkuInWarehouse() {
        UUID warehouseId = UUID.randomUUID();
        ir.platform.inventory.domain.model.Warehouse warehouse = new ir.platform.inventory.domain.model.Warehouse();
        TestEntityInitializer.initialize(warehouse);
        when(warehouses.findByIdAndDeletedAtIsNull(warehouseId)).thenReturn(Optional.of(warehouse));
        when(stockItems.findByWarehouseIdAndSkuAndDeletedAtIsNull(warehouse.getId(), "DUP"))
                .thenReturn(Optional.of(stockItem("DUP", 1, 0)));

        assertThatThrownBy(() -> service.createStockItem(
                new ir.platform.inventory.contracts.dto.CreateStockItemRequest(warehouseId, "DUP", 1, null)))
                .isInstanceOf(ir.platform.shared.kernel.exception.ConflictException.class);
    }

    @Test
    void createStockItemDefaultsLowStockThreshold() {
        UUID warehouseId = UUID.randomUUID();
        ir.platform.inventory.domain.model.Warehouse warehouse = new ir.platform.inventory.domain.model.Warehouse();
        TestEntityInitializer.initialize(warehouse);
        when(warehouses.findByIdAndDeletedAtIsNull(warehouseId)).thenReturn(Optional.of(warehouse));
        when(stockItems.findByWarehouseIdAndSkuAndDeletedAtIsNull(warehouse.getId(), "NEW"))
                .thenReturn(Optional.empty());

        StockItemResponse response = service.createStockItem(
                new ir.platform.inventory.contracts.dto.CreateStockItemRequest(warehouseId, "NEW", 10, null));

        assertThat(response.lowStockThreshold()).isEqualTo(5);
        assertThat(response.availableQuantity()).isEqualTo(10);
    }

    private StockItem stockItem(String sku, int onHand, int reserved) {
        StockItem item = new StockItem();
        TestEntityInitializer.initialize(item);
        item.setSku(sku);
        item.setQuantityOnHand(onHand);
        item.setQuantityReserved(reserved);
        item.setLowStockThreshold(1);
        return item;
    }

    private StockReservation activeReservation(StockItem item, int quantity) {
        StockReservation reservation = new StockReservation();
        TestEntityInitializer.initialize(reservation);
        reservation.setStockItem(item);
        reservation.setQuantity(quantity);
        reservation.setExpiresAt(OffsetDateTime.now().plusMinutes(15));
        return reservation;
    }
}
