package org.learningfromexperience.backoffice.shipping;

import java.math.BigDecimal;

public record QuoteRequest(BigDecimal unitPrice, int quantity, int discountPercent) {
}
