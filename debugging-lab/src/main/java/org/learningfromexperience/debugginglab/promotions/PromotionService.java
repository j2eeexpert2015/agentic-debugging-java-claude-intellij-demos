package org.learningfromexperience.debugginglab.promotions;

import java.math.BigDecimal;

/**
 * Starts and ends promotions, for example a New Year sale.
 */
public class PromotionService {

    public void start(String code, BigDecimal rate) {
        PromotionRegistry.activate(code, rate);
    }

    public void end(String code) {
        PromotionRegistry.deactivate(code);
    }
}
