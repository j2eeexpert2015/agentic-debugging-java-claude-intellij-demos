package org.learningfromexperience.debugginglab.loyaltypoints;

import java.math.BigDecimal;

/**
 * One purchase from the month's sales export.
 */
public record Purchase(String receiptNumber, Long customerId, BigDecimal amount) {
}
