package org.learningfromexperience.backoffice.coupons;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
public class CouponController {

    private final CouponService coupons;

    public CouponController(CouponService coupons) {
        this.coupons = coupons;
    }

    @GetMapping("/api/coupons/{code}/check")
    public CouponService.CouponCheck check(@PathVariable String code, @RequestParam BigDecimal cartTotal) {
        return coupons.check(code, cartTotal);
    }
}
