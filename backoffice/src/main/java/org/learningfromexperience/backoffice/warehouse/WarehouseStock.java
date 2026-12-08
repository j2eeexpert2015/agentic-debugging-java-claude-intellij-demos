package org.learningfromexperience.backoffice.warehouse;

import java.time.Instant;

public record WarehouseStock(String productCode, int available, Instant updatedAt) {

    static WarehouseStock none(String productCode) {
        return new WarehouseStock(productCode, 0, null);
    }
}
