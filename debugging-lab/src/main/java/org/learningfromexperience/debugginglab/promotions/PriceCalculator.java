package org.learningfromexperience.debugginglab.promotions;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The price a customer pays: the list price less the best active promotion, and less 5% for members.
 */
public class PriceCalculator {

    private static final BigDecimal MEMBER_RATE = new BigDecimal("0.05");

    public BigDecimal priceOf(BigDecimal listPrice) {
        return discounted(listPrice, PromotionRegistry.bestRate());
    }

    public BigDecimal memberPriceOf(BigDecimal listPrice) {
        return discounted(priceOf(listPrice), MEMBER_RATE);
    }

    private static BigDecimal discounted(BigDecimal price, BigDecimal rate) {
        return price.multiply(BigDecimal.ONE.subtract(rate)).setScale(2, RoundingMode.HALF_UP);
    }
}
