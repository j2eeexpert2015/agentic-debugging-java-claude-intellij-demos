package org.learningfromexperience.debugginglab.loyaltypoints;

import org.learningfromexperience.debugginglab.support.Money;

import java.util.List;

/**
 * Month-end loyalty points batch: credits every member with the points earned by this month's purchases and prints
 * the statements the support team checks by hand.
 */
public class PointsBatchApplication {

    static final String ACCOUNT_FILE = "loyaltypoints/accounts.csv";
    static final String PURCHASE_FILE = "loyaltypoints/purchases.csv";

    /** Members the support team checks by hand after every run. */
    static final List<Long> SPOT_CHECKS = List.of(12L, 127L, 128L, 245L);

    public static void main(String[] args) {
        List<PointsStatement> statements = run();
        int totalPoints = statements.stream().mapToInt(PointsStatement::pointsEarned).sum();
        System.out.println("Loyalty points batch finished: " + statements.size() + " members, "
                + totalPoints + " points credited");
        System.out.println();
        System.out.println("Spot checks");
        System.out.println("-----------");
        for (Long customerId : SPOT_CHECKS) {
            PointsStatement statement = statements.stream()
                    .filter(s -> s.account().customerId().equals(customerId))
                    .findFirst()
                    .orElseThrow();
            System.out.printf("Member %4d  %-18s purchases %2d  spent %16s  points %4d%n",
                    customerId, statement.account().name(), statement.purchases(),
                    Money.format(statement.spent()), statement.pointsEarned());
        }
    }

    static List<PointsStatement> run() {
        LoyaltyFileReader reader = new LoyaltyFileReader();
        List<Account> accounts = reader.readAccounts(ACCOUNT_FILE);
        List<Purchase> purchases = reader.readPurchases(PURCHASE_FILE);
        PointsCalculator calculator = new PointsCalculator();
        return accounts.stream().map(account -> calculator.statementFor(account, purchases)).toList();
    }
}
