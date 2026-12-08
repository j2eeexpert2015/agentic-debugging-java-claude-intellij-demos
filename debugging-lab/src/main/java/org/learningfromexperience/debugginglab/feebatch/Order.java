package org.learningfromexperience.debugginglab.feebatch;

/**
 * One order of the day, with the amount to invoice.
 */
public record Order(String orderId, String customer, Amount amount) {
}
