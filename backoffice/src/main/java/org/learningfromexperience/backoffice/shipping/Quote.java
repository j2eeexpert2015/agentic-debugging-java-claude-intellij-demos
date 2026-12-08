package org.learningfromexperience.backoffice.shipping;

import java.math.BigDecimal;

public record Quote(BigDecimal goods, BigDecimal discount, BigDecimal afterDiscount, BigDecimal shipping,
                   BigDecimal total) {
}
