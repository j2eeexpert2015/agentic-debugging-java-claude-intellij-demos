package org.learningfromexperience.backoffice.warehouse;

import org.learningfromexperience.backoffice.web.ConflictException;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** Reserves warehouse stock for a business customer's order. */
@Service
public class StockOrderService {

    private final WarehouseClient warehouse;

    public StockOrderService(WarehouseClient warehouse) {
        this.warehouse = warehouse;
    }

    public StockReservation reserve(String productCode, int quantity) {
        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException("Product code is required");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        String code = productCode.strip().toUpperCase(Locale.ROOT);
        WarehouseStock stock = warehouse.stockFor(code);
        if (stock.available() < quantity) {
            throw new ConflictException("Out of stock: " + code);
        }
        return new StockReservation(code, quantity, "RESERVED");
    }

    public record StockReservation(String productCode, int quantity, String status) {
    }
}
