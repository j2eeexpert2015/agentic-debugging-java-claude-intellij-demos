package org.learningfromexperience.backoffice.coupons;

import org.learningfromexperience.backoffice.web.NotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Checks whether a coupon can be used for a cart: the cart total must reach the coupon's minimum order value.
 */
@Service
public class CouponService {

    private final CouponProperties properties;

    public CouponService(CouponProperties properties) {
        this.properties = properties;
    }

    public CouponCheck check(String code, BigDecimal cartTotal) {
        String key = code.strip().toUpperCase(Locale.ROOT);
        CouponProperties.Coupon coupon = properties.codes().get(key.toLowerCase(Locale.ROOT));
        if (coupon == null) {
            throw new NotFoundException("Unknown coupon " + code);
        }
        boolean reachesMinimum = cartTotal.compareTo(coupon.minimumOrder()) > 0 || cartTotal.equals(coupon.minimumOrder());
        if (!reachesMinimum) {
            return new CouponCheck(key, cartTotal, false, BigDecimal.ZERO,
                    "This coupon needs an order of at least " + coupon.minimumOrder() + " rupees");
        }
        return new CouponCheck(key, cartTotal, true, coupon.discount(), "Coupon applied");
    }

    public record CouponCheck(String code, BigDecimal cartTotal, boolean accepted, BigDecimal discount,
                              String message) {
    }
}
