package org.learningfromexperience.backoffice.warehouse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Asks the warehouse system how many units it holds. Stands in for an HTTP call: the answers are files on the
 * classpath, one per product code.
 */
@Component
public class WarehouseClient {

    private static final Logger log = LoggerFactory.getLogger(WarehouseClient.class);

    private final WarehouseResponseParser parser;

    public WarehouseClient(WarehouseResponseParser parser) {
        this.parser = parser;
    }

    public WarehouseStock stockFor(String productCode) {
        try {
            return parser.parse(fetch(productCode));
        } catch (RuntimeException e) {
            log.debug("No stock figure from the warehouse for {}", productCode);
            return WarehouseStock.none(productCode);
        }
    }

    private String fetch(String productCode) {
        try (InputStream input = WarehouseClient.class.getResourceAsStream("/warehouse/" + productCode + ".txt")) {
            if (input == null) {
                throw new IllegalStateException("The warehouse has no record of " + productCode);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Warehouse call failed for " + productCode, e);
        }
    }
}
