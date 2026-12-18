package ir.platform.inventory.application;

import ir.platform.inventory.contracts.dto.CreateStockItemRequest;
import ir.platform.inventory.contracts.dto.CreateWarehouseRequest;
import ir.platform.inventory.contracts.dto.StockItemResponse;
import ir.platform.inventory.contracts.dto.StockReservationResponse;
import ir.platform.inventory.contracts.dto.WarehouseResponse;
import ir.platform.inventory.contracts.port.InventoryPort;
import ir.platform.inventory.domain.model.ReservationStatus;
import ir.platform.inventory.domain.model.StockItem;
import ir.platform.inventory.domain.model.StockReservation;
import ir.platform.inventory.domain.model.Warehouse;
import ir.platform.inventory.infrastructure.persistence.StockItemJpaRepository;
import ir.platform.inventory.infrastructure.persistence.StockReservationJpaRepository;
import ir.platform.inventory.infrastructure.persistence.WarehouseJpaRepository;
import ir.platform.shared.kernel.exception.BusinessRuleViolationException;
import ir.platform.shared.kernel.exception.ConflictException;
import ir.platform.shared.kernel.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryService implements InventoryPort {

    private static final int DEFAULT_RESERVATION_TTL_MINUTES = 15;
    private static final int MAX_RESERVATION_TTL_MINUTES = 120;
    private static final int DEFAULT_LOW_STOCK_THRESHOLD = 5;

    private final WarehouseJpaRepository warehouses;
    private final StockItemJpaRepository stockItems;
    private final StockReservationJpaRepository reservations;

    public InventoryService(WarehouseJpaRepository warehouses,
                            StockItemJpaRepository stockItems,
                            StockReservationJpaRepository reservations) {
        this.warehouses = warehouses;
        this.stockItems = stockItems;
        this.reservations = reservations;
    }

    @Transactional
    public WarehouseResponse createWarehouse(CreateWarehouseRequest request) {
        String name = request.name().trim();
        if (warehouses.existsByNameAndDeletedAtIsNull(name)) {
            throw new ConflictException("Warehouse already exists: " + name);
        }
        Warehouse warehouse = new Warehouse();
        warehouse.setName(name);
        warehouse.setCity(request.city().trim());
        warehouse.setAddress(request.address().trim());
        warehouse.setActive(true);
        return toResponse(warehouses.save(warehouse));
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> listWarehouses() {
        return warehouses.findAllByDeletedAtIsNullOrderByNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StockItemResponse createStockItem(CreateStockItemRequest request) {
        Warehouse warehouse = warehouses.findByIdAndDeletedAtIsNull(request.warehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found"));
        String sku = request.sku().trim();
        if (stockItems.findByWarehouseIdAndSkuAndDeletedAtIsNull(warehouse.getId(), sku).isPresent()) {
            throw new ConflictException("Stock item already exists for SKU " + sku + " in this warehouse");
        }
        StockItem item = new StockItem();
        item.setWarehouse(warehouse);
        item.setSku(sku);
        item.setQuantityOnHand(request.quantityOnHand());
        item.setQuantityReserved(0);
        item.setLowStockThreshold(request.lowStockThreshold() == null
                ? DEFAULT_LOW_STOCK_THRESHOLD
                : request.lowStockThreshold());
        return toResponse(stockItems.save(item));
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> listStockItems(UUID warehouseId, String sku) {
        List<StockItem> items;
        if (warehouseId != null) {
            items = stockItems.findByWarehouseIdAndDeletedAtIsNullOrderBySkuAsc(warehouseId);
        } else if (sku != null && !sku.isBlank()) {
            items = stockItems.findBySkuAndDeletedAtIsNull(sku.trim());
        } else {
            items = stockItems.findAllByDeletedAtIsNullOrderBySkuAsc();
        }
        return items.stream().map(this::toResponse).toList();
    }

    @Transactional
    public StockItemResponse adjustStock(UUID stockItemId, int quantityDelta) {
        StockItem item = stockItems.findByIdAndDeletedAtIsNull(stockItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Stock item not found"));
        item.adjust(quantityDelta);
        return toResponse(stockItems.save(item));
    }

    @Transactional(readOnly = true)
    public int available(String sku) {
        return stockItems.findBySkuAndDeletedAtIsNull(sku).stream()
                .mapToInt(StockItem::availableQuantity)
                .sum();
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isTracked(String sku) {
        if (sku == null || sku.isBlank()) {
            return false;
        }
        return !stockItems.findBySkuAndDeletedAtIsNull(sku.trim()).isEmpty();
    }

    @Transactional(readOnly = true)
    public List<StockItemResponse> listLowStockItems() {
        return stockItems.findAllByDeletedAtIsNullOrderBySkuAsc().stream()
                .filter(StockItem::isLowStock)
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public boolean lowStock(String sku) {
        if (sku == null || sku.isBlank()) {
            return false;
        }
        return stockItems.findBySkuAndDeletedAtIsNull(sku.trim()).stream()
                .anyMatch(StockItem::isLowStock);
    }

    @Transactional
    @Override
    public StockReservationResponse reserve(String sku, int quantity, UUID cartItemRefId) {
        return reserve(sku, quantity, cartItemRefId, null);
    }

    @Transactional
    public StockReservationResponse reserve(String sku, int quantity, UUID cartItemRefId, Integer ttlMinutes) {
        if (quantity <= 0) {
            throw new BusinessRuleViolationException("Reservation quantity must be positive");
        }
        int ttl = ttlMinutes == null ? DEFAULT_RESERVATION_TTL_MINUTES : ttlMinutes;
        if (ttl <= 0 || ttl > MAX_RESERVATION_TTL_MINUTES) {
            throw new BusinessRuleViolationException("Reservation TTL must be between 1 and "
                    + MAX_RESERVATION_TTL_MINUTES + " minutes");
        }
        StockItem target = stockItems.findBySkuAndDeletedAtIsNull(sku).stream()
                .filter(item -> item.availableQuantity() >= quantity)
                .max(Comparator.comparingInt(StockItem::availableQuantity))
                .orElseThrow(() -> new BusinessRuleViolationException("Insufficient stock for SKU " + sku));
        target.reserve(quantity);
        stockItems.save(target);

        StockReservation reservation = new StockReservation();
        reservation.setStockItem(target);
        reservation.setCartItemRefId(cartItemRefId);
        reservation.setQuantity(quantity);
        reservation.setExpiresAt(OffsetDateTime.now().plusMinutes(ttl));
        return toResponse(reservations.save(reservation));
    }

    @Transactional
    @Override
    public void release(UUID reservationId) {
        StockReservation reservation = activeReservation(reservationId);
        StockItem item = reservation.getStockItem();
        item.release(reservation.getQuantity());
        stockItems.save(item);
        reservation.release();
        reservations.save(reservation);
    }

    @Transactional
    @Override
    public void consume(UUID reservationId) {
        StockReservation reservation = activeReservation(reservationId);
        StockItem item = reservation.getStockItem();
        item.consume(reservation.getQuantity());
        stockItems.save(item);
        reservation.consume();
        reservations.save(reservation);
    }

    @Transactional(readOnly = true)
    public List<StockReservationResponse> listReservations(UUID cartItemRefId) {
        return reservations.findByCartItemRefIdOrderByCreatedAtDesc(cartItemRefId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public void releaseByReference(UUID referenceId) {
        activeReservationsByReference(referenceId).forEach(reservation -> {
            StockItem item = reservation.getStockItem();
            item.release(reservation.getQuantity());
            stockItems.save(item);
            reservation.release();
            reservations.save(reservation);
        });
    }

    @Transactional
    @Override
    public void consumeByReference(UUID referenceId) {
        activeReservationsByReference(referenceId).forEach(reservation -> {
            StockItem item = reservation.getStockItem();
            item.consume(reservation.getQuantity());
            stockItems.save(item);
            reservation.consume();
            reservations.save(reservation);
        });
    }

    private List<StockReservation> activeReservationsByReference(UUID referenceId) {
        if (referenceId == null) {
            return List.of();
        }
        return reservations.findByCartItemRefIdOrderByCreatedAtDesc(referenceId).stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.ACTIVE)
                .toList();
    }

    @Transactional
    public int expireOverdueReservations() {
        List<StockReservation> overdue = reservations.findByStatusAndExpiresAtBefore(
                ReservationStatus.ACTIVE, OffsetDateTime.now());
        for (StockReservation reservation : overdue) {
            StockItem item = reservation.getStockItem();
            item.release(reservation.getQuantity());
            stockItems.save(item);
            reservation.expire();
            reservations.save(reservation);
        }
        return overdue.size();
    }

    private StockReservation activeReservation(UUID reservationId) {
        StockReservation reservation = reservations.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new BusinessRuleViolationException("Reservation is not active");
        }
        return reservation;
    }

    private WarehouseResponse toResponse(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.getId(),
                warehouse.getName(),
                warehouse.getCity(),
                warehouse.getAddress(),
                warehouse.isActive());
    }

    private StockItemResponse toResponse(StockItem item) {
        return new StockItemResponse(
                item.getId(),
                item.getWarehouse().getId(),
                item.getSku(),
                item.getQuantityOnHand(),
                item.getQuantityReserved(),
                item.availableQuantity(),
                item.getLowStockThreshold(),
                item.isLowStock());
    }

    private StockReservationResponse toResponse(StockReservation reservation) {
        return new StockReservationResponse(
                reservation.getId(),
                reservation.getStockItem().getId(),
                reservation.getStockItem().getSku(),
                reservation.getQuantity(),
                reservation.getStatus().name(),
                reservation.getExpiresAt(),
                reservation.getCreatedAt(),
                reservation.getResolvedAt());
    }
}
