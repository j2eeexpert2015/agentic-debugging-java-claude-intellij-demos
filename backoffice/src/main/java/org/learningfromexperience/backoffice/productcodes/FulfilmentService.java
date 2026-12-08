package org.learningfromexperience.backoffice.productcodes;

import org.springframework.stereotype.Service;

/** Accepts a pick request for the warehouse once the product code is valid. */
@Service
public class FulfilmentService {

    private final ProductCodeNormalizer normalizer;
    private final ProductCodeValidator validator;

    public FulfilmentService(ProductCodeNormalizer normalizer, ProductCodeValidator validator) {
        this.normalizer = normalizer;
        this.validator = validator;
    }

    public PickRequest accept(String code, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        String productCode = normalizer.normalize(code);
        validator.validate(productCode);
        return new PickRequest(productCode, quantity, "ACCEPTED");
    }

    public record PickRequest(String productCode, int quantity, String status) {
    }
}
