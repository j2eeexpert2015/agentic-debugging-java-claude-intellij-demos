package org.learningfromexperience.backoffice.coupons;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.Map;

/** The coupons the marketing team has set up, by code. */
@ConfigurationProperties("coupons")
public record CouponProperties(Map<String, Coupon> codes) {

    public record Coupon(BigDecimal discount, BigDecimal minimumOrder) {
    }
}
