package org.learningfromexperience.backoffice.supplierstock;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Locale;

@ConfigurationProperties("supplier")
public record SupplierProperties(String name, Locale locale) {
}
