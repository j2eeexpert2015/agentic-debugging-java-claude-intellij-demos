package org.learningfromexperience.backoffice.supplierstock;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SupplierStockController {

    private final SupplierStockService service;

    public SupplierStockController(SupplierStockService service) {
        this.service = service;
    }

    @GetMapping("/api/supplier-stock/{productId}")
    public SupplierStockService.SupplierAvailability check(@PathVariable String productId,
                                                           @RequestParam int quantity) {
        return service.check(productId, quantity);
    }
}
