package org.learningfromexperience.backoffice.memberprices;

import org.learningfromexperience.backoffice.web.NotFoundException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/** The products and customers the back office works with (the same as in ShopFlow). */
@Component
public class ShopDirectory {

    private final List<Product> products = List.of(
            new Product("P-HEADPHONES", "Wireless Headphones", new BigDecimal("2999.00")),
            new Product("P-WATCH", "Smart Watch", new BigDecimal("4499.00")),
            new Product("P-BACKPACK", "Laptop Backpack", new BigDecimal("1299.00")),
            new Product("P-KEYBOARD", "Mechanical Keyboard", new BigDecimal("3199.00")));

    private final List<Customer> customers = List.of(
            new Customer("C-1001", "Asha Verma", true),
            new Customer("C-1002", "Ravi Kumar", false));

    public Product product(String id) {
        return products.stream().filter(p -> p.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Unknown product " + id));
    }

    public Customer customer(String id) {
        return customers.stream().filter(c -> c.id().equals(id)).findFirst()
                .orElseThrow(() -> new NotFoundException("Unknown customer " + id));
    }
}
