package org.learningfromexperience.backoffice.memberprices;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The price a customer pays: members of ShopFlow Plus get 10% off every product.
 */
@Service
public class MemberPriceService {

    private static final BigDecimal MEMBER_RATE = new BigDecimal("0.90");

    private final ShopDirectory directory;

    public MemberPriceService(ShopDirectory directory) {
        this.directory = directory;
    }

    @Cacheable(cacheNames = "customerPrices", key = "#productId")
    public BigDecimal priceFor(String productId, String customerId) {
        Product product = directory.product(productId);
        Customer customer = directory.customer(customerId);
        if (customer.member()) {
            return product.listPrice().multiply(MEMBER_RATE).setScale(2, RoundingMode.HALF_UP);
        }
        return product.listPrice();
    }
}
