package org.learningfromexperience.debugginglab.feebatch;

import java.math.BigDecimal;

/**
 * An amount in rupees that charges can be added to.
 */
public final class Amount {

    private BigDecimal value = BigDecimal.ZERO;

    public void set(BigDecimal value) {
        this.value = value;
    }

    public void add(BigDecimal charge) {
        value = value.add(charge);
    }

    public BigDecimal value() {
        return value;
    }
}
