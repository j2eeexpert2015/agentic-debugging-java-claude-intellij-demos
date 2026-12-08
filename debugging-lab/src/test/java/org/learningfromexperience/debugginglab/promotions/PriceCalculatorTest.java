package org.learningfromexperience.debugginglab.promotions;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Tag("flaky")
class PriceCalculatorTest {

    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void customersPayTheListPrice() {
        assertEquals(new BigDecimal("1200.00"), calculator.priceOf(new BigDecimal("1200.00")));
    }

    @Test
    void membersGetFivePercentOff() {
        assertEquals(new BigDecimal("1140.00"), calculator.memberPriceOf(new BigDecimal("1200.00")));
    }
}
