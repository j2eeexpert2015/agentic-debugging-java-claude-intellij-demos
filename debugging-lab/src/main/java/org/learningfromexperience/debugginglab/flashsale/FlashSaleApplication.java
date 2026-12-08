package org.learningfromexperience.debugginglab.flashsale;

import org.learningfromexperience.debugginglab.support.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Midnight flash sale: one Smart Watch at a special price, and two buyers who click Buy at the same moment.
 */
public class FlashSaleApplication {

    static final String PRODUCT = "Smart Watch";
    static final BigDecimal PRICE = new BigDecimal("1999.00");
    static final List<String> BUYERS = List.of("Asha Verma", "Ravi Kumar");

    public static void main(String[] args) throws Exception {
        System.out.println("Flash sale: " + PRODUCT + " for " + Money.format(PRICE) + ", 1 unit");
        System.out.println();
        FlashSaleCounter counter = new FlashSaleCounter(PRODUCT, PRICE, 1, new PaymentGateway());
        for (SaleResult result : run(counter)) {
            System.out.printf("%-12s %-10s %s%n", result.buyer(), result.confirmed() ? "CONFIRMED" : "REJECTED",
                    result.message());
        }
        System.out.println();
        System.out.println("Units left: " + counter.unitsLeft());
    }

    static List<SaleResult> run(FlashSaleCounter counter) throws Exception {
        try (ExecutorService checkout = Executors.newFixedThreadPool(BUYERS.size())) {
            List<Future<SaleResult>> attempts = new ArrayList<>();
            for (String buyer : BUYERS) {
                attempts.add(checkout.submit(() -> counter.buy(buyer)));
            }
            List<SaleResult> results = new ArrayList<>();
            for (Future<SaleResult> attempt : attempts) {
                results.add(attempt.get());
            }
            return results;
        }
    }
}
