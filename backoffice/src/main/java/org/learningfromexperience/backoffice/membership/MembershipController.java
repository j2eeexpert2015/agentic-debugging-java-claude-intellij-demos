package org.learningfromexperience.backoffice.membership;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
public class MembershipController {

    private final PointsLedger ledger;
    private final TierPolicy tiers;

    public MembershipController(PointsLedger ledger, TierPolicy tiers) {
        this.ledger = ledger;
        this.tiers = tiers;
    }

    @GetMapping("/api/members/{memberId}/tier")
    public MemberTier tier(@PathVariable String memberId) {
        String id = memberId.strip().toUpperCase(Locale.ROOT);
        int points = ledger.totalPoints(id);
        return new MemberTier(id, points, tiers.tierFor(points));
    }

    public record MemberTier(String memberId, int points, String tier) {
    }
}
