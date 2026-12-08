package org.learningfromexperience.debugginglab.feebatch;

import org.learningfromexperience.debugginglab.support.Money;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Daily invoicing run: reads the day's orders, adds the handling fee to each and prints the amounts to invoice.
 */
public class HandlingFeeBatchApplication {

    static final String ORDER_FILE = "feebatch/orders.csv";

    public static void main(String[] args) {
        List<Order> orders = run();
        System.out.println("Handling fee batch finished: " + orders.size() + " orders, handling fee "
                + Money.format(HandlingFeeBatch.HANDLING_FEE) + " each");
        System.out.println();
        System.out.println("First orders to invoice");
        System.out.println("-----------------------");
        for (Order order : orders.subList(0, 5)) {
            System.out.printf("%s  %-18s %16s%n", order.orderId(), order.customer(), Money.format(order.amount().value()));
        }
        BigDecimal total = orders.stream().map(o -> o.amount().value()).reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println();
        System.out.println("Total to invoice: " + Money.format(total));
    }

    static List<Order> run() {
        List<Order> orders = read(ORDER_FILE);
        new HandlingFeeBatch().applyFees(orders);
        return orders;
    }

    static List<Order> read(String classpathResource) {
        InputStream input = HandlingFeeBatchApplication.class.getClassLoader().getResourceAsStream(classpathResource);
        if (input == null) {
            throw new IllegalArgumentException("Order file not found: " + classpathResource);
        }
        OrderLineParser parser = new OrderLineParser();
        List<Order> orders = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    orders.add(parser.parse(line));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return orders;
    }
}
