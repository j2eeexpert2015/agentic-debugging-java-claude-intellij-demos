package org.learningfromexperience.backoffice.productcodes;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/** Warehouse product codes: "SKU-" and three digits. */
@Component
public class ProductCodeValidator {

    private static final Pattern FORMAT = Pattern.compile("SKU-\\d{3}");

    public void validate(String code) {
        if (!FORMAT.matcher(code).matches()) {
            throw new IllegalArgumentException("Unknown product code");
        }
    }
}
