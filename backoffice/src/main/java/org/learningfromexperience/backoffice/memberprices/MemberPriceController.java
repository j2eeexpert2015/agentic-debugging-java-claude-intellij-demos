package org.learningfromexperience.backoffice.memberprices;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class MemberPriceController {

    private final MemberPriceService prices;
    private final ShopDirectory directory;

    public MemberPriceController(MemberPriceService prices, ShopDirectory directory) {
        this.prices = prices;
        this.directory = directory;
    }

    @GetMapping("/api/prices/{productId}")
    public CustomerPrice price(@PathVariable String productId, @RequestParam String customer) {
        Customer c = directory.customer(customer);
        Product p = directory.product(productId);
        return new CustomerPrice(p.id(), p.name(), c.id(), c.name(), c.member(), p.listPrice(),
                prices.priceFor(productId, customer));
    }

    public record CustomerPrice(String productId, String product, String customerId, String customer, boolean member,
                                BigDecimal listPrice, BigDecimal price) {
    }
}
