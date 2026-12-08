package org.learningfromexperience.backoffice.warehouse;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StockOrderController {

    private final StockOrderService stockOrders;

    public StockOrderController(StockOrderService stockOrders) {
        this.stockOrders = stockOrders;
    }

    @PostMapping("/api/stock-orders")
    public StockOrderService.StockReservation reserve(@RequestBody StockOrderBody body) {
        return stockOrders.reserve(body.productCode(), body.quantity());
    }

    public record StockOrderBody(String productCode, int quantity) {
    }
}
