package org.learningfromexperience.debugginglab.flashsale;

import java.math.BigDecimal;

/**
 * Stands in for the card payment provider: an authorisation takes about 300 ms.
 */
public class PaymentGateway {

    public String authorise(String buyer, BigDecimal amount) {
        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Payment interrupted", e);
        }
        return "AUTH-" + buyer.toUpperCase().replace(' ', '-');
    }
}
