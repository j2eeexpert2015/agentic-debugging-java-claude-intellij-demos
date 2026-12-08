package org.learningfromexperience.backoffice.warehouse;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.Properties;

/** Reads the warehouse system's stock answer: productCode, available and updatedAt. */
@Component
public class WarehouseResponseParser {

    public WarehouseStock parse(String body) {
        Properties fields = new Properties();
        try {
            fields.load(new StringReader(body));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new WarehouseStock(
                fields.getProperty("productCode"),
                Integer.parseInt(fields.getProperty("available").trim()),
                Instant.parse(fields.getProperty("updatedAt").trim()));
    }
}
