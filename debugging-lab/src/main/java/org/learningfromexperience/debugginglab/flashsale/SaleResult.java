package org.learningfromexperience.debugginglab.flashsale;

/**
 * The outcome of one buyer's attempt.
 */
public record SaleResult(String buyer, boolean confirmed, String message) {
}
