package org.learningfromexperience.debugginglab.loyaltypoints;

import java.math.BigDecimal;
import java.util.List;

/**
 * Monthly loyalty points: one point per full 100 rupees spent in the month.
 */
public class PointsCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public PointsStatement statementFor(Account account, List<Purchase> purchases) {
        int count = 0;
        BigDecimal spent = BigDecimal.ZERO;
        for (Purchase purchase : purchases) {
            if (purchase.customerId() == account.customerId()) {
                count++;
                spent = spent.add(purchase.amount());
            }
        }
        int points = spent.divideToIntegralValue(HUNDRED).intValue();
        return new PointsStatement(account, count, spent, points);
    }
}
