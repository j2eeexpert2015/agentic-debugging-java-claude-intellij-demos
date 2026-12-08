package org.learningfromexperience.debugginglab.promotions;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The promotions that are active in the shop right now, by code, with their discount rate (0.20 = 20%).
 */
public final class PromotionRegistry {

    private static final Map<String, BigDecimal> ACTIVE = new ConcurrentHashMap<>();

    private PromotionRegistry() {
    }

    static void activate(String code, BigDecimal rate) {
        if (rate.signum() < 0 || rate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("A discount rate must be between 0 and 1: " + rate);
        }
        ACTIVE.put(code, rate);
    }

    static void deactivate(String code) {
        ACTIVE.remove(code);
    }

    public static BigDecimal bestRate() {
        return ACTIVE.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
    }

    public static boolean isActive(String code) {
        return ACTIVE.containsKey(code);
    }
}
