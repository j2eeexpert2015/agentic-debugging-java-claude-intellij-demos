package org.learningfromexperience.backoffice.shipping;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Quotes an order for the customer service team: goods, discount, delivery and total. */
@Service
public class QuoteService {

    private final ShippingService shipping;

    public QuoteService(ShippingService shipping) {
        this.shipping = shipping;
    }

    public Quote quote(QuoteRequest request) {
        if (request.quantity() < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        if (request.unitPrice() == null || request.unitPrice().signum() < 0) {
            throw new IllegalArgumentException("Unit price must not be negative");
        }
        if (request.discountPercent() < 0 || request.discountPercent() > 100) {
            throw new IllegalArgumentException("Discount must be between 0 and 100 percent");
        }
        BigDecimal goods = request.unitPrice().multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = goods.multiply(BigDecimal.valueOf(request.discountPercent()).movePointLeft(2))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal afterDiscount = goods.subtract(discount);
        BigDecimal delivery = shipping.chargeFor(afterDiscount);
        return new Quote(goods, discount, afterDiscount, delivery, afterDiscount.add(delivery));
    }
}
