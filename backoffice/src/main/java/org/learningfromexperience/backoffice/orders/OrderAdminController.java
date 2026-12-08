package org.learningfromexperience.backoffice.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderAdminController {

    private final OrderAdminService orders;
    private final StockService stock;

    public OrderAdminController(OrderAdminService orders, StockService stock) {
        this.orders = orders;
        this.stock = stock;
    }

    @GetMapping("/api/orders/{orderId}")
    public OrderView get(@PathVariable String orderId) {
        return orders.get(orderId);
    }

    @PutMapping("/api/orders/{orderId}/delivery-note")
    public OrderView deliveryNote(@PathVariable String orderId, @RequestBody DeliveryNote body) {
        return orders.updateDeliveryNote(orderId, body.deliveryNote());
    }

    @PutMapping("/api/orders/{orderId}/quantity")
    public OrderView quantity(@PathVariable String orderId, @RequestBody Quantity body) {
        return orders.changeQuantity(orderId, body.quantity());
    }

    @PostMapping("/api/orders/{orderId}/confirm")
    public OrderView confirm(@PathVariable String orderId) {
        return orders.confirm(orderId);
    }

    @GetMapping("/api/stock/{productCode}")
    public Stock stock(@PathVariable String productCode) {
        return new Stock(productCode, stock.available(productCode));
    }

    public record DeliveryNote(String deliveryNote) {
    }

    public record Quantity(int quantity) {
    }

    public record Stock(String productCode, int available) {
    }
}
