package org.learningfromexperience.debugginglab.loyaltypoints;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Reads the member register (customerId,name,pointsBalance) and the sales export (receipt,customerId,amount).
 */
public class LoyaltyFileReader {

    public List<Account> readAccounts(String classpathResource) {
        return read(classpathResource, fields -> new Account(
                Long.valueOf(fields[0].trim()), fields[1].trim(), Integer.parseInt(fields[2].trim())));
    }

    public List<Purchase> readPurchases(String classpathResource) {
        return read(classpathResource, fields -> new Purchase(
                fields[0].trim(), Long.valueOf(fields[1].trim()), new BigDecimal(fields[2].trim())));
    }

    private <T> List<T> read(String classpathResource, Function<String[], T> mapper) {
        InputStream input = getClass().getClassLoader().getResourceAsStream(classpathResource);
        if (input == null) {
            throw new IllegalArgumentException("File not found: " + classpathResource);
        }
        List<T> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    rows.add(mapper.apply(line.split(",", -1)));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows;
    }
}
