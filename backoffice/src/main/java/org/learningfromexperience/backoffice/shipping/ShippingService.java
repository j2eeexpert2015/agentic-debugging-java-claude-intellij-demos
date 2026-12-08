package org.learningfromexperience.backoffice.shipping;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Delivery charge: free from 500 rupees, otherwise 50 rupees. */
@Service
public class ShippingService {

    private static final BigDecimal FREE_FROM = new BigDecimal("500.00");
    private static final BigDecimal STANDARD_CHARGE = new BigDecimal("50.00");

    public BigDecimal chargeFor(BigDecimal amount) {
        return amount.compareTo(FREE_FROM) >= 0 ? BigDecimal.ZERO.setScale(2) : STANDARD_CHARGE;
    }
}
