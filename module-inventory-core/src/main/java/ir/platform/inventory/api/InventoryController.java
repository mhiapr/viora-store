package ir.platform.inventory.api;

import ir.platform.inventory.application.InventoryService;
import ir.platform.inventory.contracts.dto.AdjustStockRequest;
import ir.platform.inventory.contracts.dto.CreateStockItemRequest;
import ir.platform.inventory.contracts.dto.CreateWarehouseRequest;
import ir.platform.inventory.contracts.dto.ReserveStockRequest;
import ir.platform.inventory.contracts.dto.StockAvailabilityResponse;
import ir.platform.inventory.contracts.dto.StockItemResponse;
import ir.platform.inventory.contracts.dto.StockReservationResponse;
import ir.platform.inventory.contracts.dto.WarehouseResponse;
import ir.platform.shared.kernel.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/warehouses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<WarehouseResponse> createWarehouse(@Valid @RequestBody CreateWarehouseRequest request) {
        return ApiResponse.of(inventoryService.createWarehouse(request));
    }

    @GetMapping("/warehouses")
    public ApiResponse<List<WarehouseResponse>> listWarehouses() {
        return ApiResponse.of(inventoryService.listWarehouses());
    }

    @PostMapping("/stock-items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockItemResponse> createStockItem(@Valid @RequestBody CreateStockItemRequest request) {
        return ApiResponse.of(inventoryService.createStockItem(request));
    }

    @GetMapping("/stock-items")
    public ApiResponse<List<StockItemResponse>> listStockItems(@RequestParam(required = false) UUID warehouseId,
                                                               @RequestParam(required = false) String sku) {
        return ApiResponse.of(inventoryService.listStockItems(warehouseId, sku));
    }

    @PostMapping("/stock-items/{stockItemId}/adjust")
    public ApiResponse<StockItemResponse> adjustStock(@PathVariable UUID stockItemId,
                                                      @Valid @RequestBody AdjustStockRequest request) {
        return ApiResponse.of(inventoryService.adjustStock(stockItemId, request.quantityDelta()));
    }

    @GetMapping("/availability/{sku}")
    public ApiResponse<StockAvailabilityResponse> availability(@PathVariable String sku) {
        return ApiResponse.of(new StockAvailabilityResponse(sku, inventoryService.available(sku)));
    }

    @GetMapping("/low-stock")
    public ApiResponse<List<StockItemResponse>> lowStock() {
        return ApiResponse.of(inventoryService.listLowStockItems());
    }

    @PostMapping("/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<StockReservationResponse> reserve(@Valid @RequestBody ReserveStockRequest request) {
        return ApiResponse.of(inventoryService.reserve(
                request.sku(), request.quantity(), request.cartItemRefId(), request.ttlMinutes()));
    }

    @GetMapping("/reservations")
    public ApiResponse<List<StockReservationResponse>> listReservations(@RequestParam UUID cartItemRefId) {
        return ApiResponse.of(inventoryService.listReservations(cartItemRefId));
    }

    @PostMapping("/reservations/{reservationId}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable UUID reservationId) {
        inventoryService.release(reservationId);
    }

    @PostMapping("/reservations/{reservationId}/consume")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void consume(@PathVariable UUID reservationId) {
        inventoryService.consume(reservationId);
    }

    @PostMapping("/reservations/expire-overdue")
    public ApiResponse<Integer> expireOverdue() {
        return ApiResponse.of(inventoryService.expireOverdueReservations());
    }
}
