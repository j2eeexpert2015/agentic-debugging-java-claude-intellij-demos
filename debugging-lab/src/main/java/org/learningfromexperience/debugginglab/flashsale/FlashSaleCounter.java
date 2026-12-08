package org.learningfromexperience.debugginglab.flashsale;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Sells the units of one flash-sale product. Several buyers can check out at the same moment.
 */
public class FlashSaleCounter {

    private final String product;
    private final BigDecimal price;
    private final PaymentGateway payments;
    private final AtomicInteger unitsLeft;

    public FlashSaleCounter(String product, BigDecimal price, int units, PaymentGateway payments) {
        this.product = product;
        this.price = price;
        this.unitsLeft = new AtomicInteger(units);
        this.payments = payments;
    }

    public SaleResult buy(String buyer) {
        if (unitsLeft.get() < 1) {
            return new SaleResult(buyer, false, "Sold out");
        }
        String authorisation = payments.authorise(buyer, price);
        unitsLeft.decrementAndGet();
        return new SaleResult(buyer, true, product + " confirmed, payment " + authorisation);
    }

    public int unitsLeft() {
        return unitsLeft.get();
    }
}
