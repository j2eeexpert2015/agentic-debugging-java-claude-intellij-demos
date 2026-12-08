package org.learningfromexperience.backoffice.memberprices;

import java.math.BigDecimal;

public record Product(String id, String name, BigDecimal listPrice) {
}
