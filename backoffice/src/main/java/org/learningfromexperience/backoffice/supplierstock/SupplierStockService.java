package org.learningfromexperience.backoffice.supplierstock;

import org.springframework.stereotype.Service;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Properties;

/**
 * Checks whether the supplier can deliver a quantity before the buying team places a purchase order.
 */
@Service
public class SupplierStockService {

    private final SupplierClient client;
    private final SupplierProperties supplier;

    public SupplierStockService(SupplierClient client, SupplierProperties supplier) {
        this.client = client;
        this.supplier = supplier;
    }

    public SupplierAvailability check(String productId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        Properties report = client.stockReport(productId);
        String reported = report.getProperty("available");
        int available = parseQuantity(reported);
        return new SupplierAvailability(supplier.name(), productId, reported, available, quantity,
                available >= quantity);
    }

    private int parseQuantity(String text) {
        try {
            return NumberFormat.getIntegerInstance(supplier.locale()).parse(text.trim()).intValue();
        } catch (ParseException e) {
            throw new IllegalStateException("Unreadable quantity from the supplier: " + text, e);
        }
    }

    public record SupplierAvailability(String supplier, String productId, String reported, int available,
                                       int requested, boolean canDeliver) {
    }
}
