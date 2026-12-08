package org.learningfromexperience.debugginglab.loyaltypoints;

/**
 * A loyalty account from the member register.
 */
public record Account(Long customerId, String name, int pointsBalance) {
}
