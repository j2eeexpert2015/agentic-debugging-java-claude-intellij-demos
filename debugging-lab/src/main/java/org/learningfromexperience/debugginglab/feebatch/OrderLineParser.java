package org.learningfromexperience.debugginglab.feebatch;

import java.math.BigDecimal;

/**
 * Turns a line of the daily order export (orderId,customer,amount) into an order.
 */
public class OrderLineParser {

    private final Amount amount = new Amount();

    public Order parse(String line) {
        String[] fields = line.split(",", -1);
        amount.set(new BigDecimal(fields[2].trim()));
        return new Order(fields[0].trim(), fields[1].trim(), amount);
    }
}
