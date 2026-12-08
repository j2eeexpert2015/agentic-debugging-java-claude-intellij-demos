package org.learningfromexperience.backoffice.supplierstock;

import org.learningfromexperience.backoffice.web.NotFoundException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/**
 * Asks the supplier how many units of a product they can deliver. Stands in for the supplier's stock API: its
 * answers are files on the classpath, one per product.
 */
@Component
public class SupplierClient {

    public Properties stockReport(String productId) {
        try (InputStream input = SupplierClient.class.getResourceAsStream("/supplier/" + productId + ".properties")) {
            if (input == null) {
                throw new NotFoundException("The supplier does not deliver " + productId);
            }
            Properties report = new Properties();
            report.load(input);
            return report;
        } catch (IOException e) {
            throw new UncheckedIOException("Supplier stock request failed for " + productId, e);
        }
    }
}
