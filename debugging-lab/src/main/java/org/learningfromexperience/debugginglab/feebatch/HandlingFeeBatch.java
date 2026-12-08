package org.learningfromexperience.debugginglab.feebatch;

import java.math.BigDecimal;
import java.util.List;

/**
 * Adds the handling fee to every order before the invoices are printed.
 */
public class HandlingFeeBatch {

    static final BigDecimal HANDLING_FEE = new BigDecimal("49.00");

    public void applyFees(List<Order> orders) {
        for (Order order : orders) {
            order.amount().add(HANDLING_FEE);
        }
    }
}
