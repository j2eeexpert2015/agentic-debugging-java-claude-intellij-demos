package org.learningfromexperience.debugginglab.promotions;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("flaky")
class FestivePromotionTest {

    private final PromotionService promotions = new PromotionService();
    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void festiveSaleTakesTwentyPercentOff() {
        promotions.start("DIWALI20", new BigDecimal("0.20"));

        assertTrue(PromotionRegistry.isActive("DIWALI20"));
        assertEquals(new BigDecimal("960.00"), calculator.priceOf(new BigDecimal("1200.00")));
    }

    @Test
    void theBestPromotionWins() {
        promotions.start("WEEKEND10", new BigDecimal("0.10"));
        promotions.start("DIWALI20", new BigDecimal("0.20"));

        assertEquals(new BigDecimal("0.20"), PromotionRegistry.bestRate());
        promotions.end("WEEKEND10");
    }
}
