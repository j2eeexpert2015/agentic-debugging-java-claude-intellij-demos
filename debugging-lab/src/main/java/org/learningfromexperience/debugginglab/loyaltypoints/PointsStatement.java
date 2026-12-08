package org.learningfromexperience.debugginglab.loyaltypoints;

import java.math.BigDecimal;

/**
 * What one customer bought this month and the points it earned.
 */
public record PointsStatement(Account account, int purchases, BigDecimal spent, int pointsEarned) {
}
