package org.learningfromexperience.backoffice.membership;

import org.springframework.stereotype.Component;

/** A member's tier: the first configured tier whose minimum points the member has reached. */
@Component
public class TierPolicy {

    private final MembershipProperties properties;

    public TierPolicy(MembershipProperties properties) {
        this.properties = properties;
    }

    public String tierFor(int points) {
        for (MembershipProperties.Tier tier : properties.tiers()) {
            if (points >= tier.minimumPoints()) {
                return tier.name();
            }
        }
        return "NONE";
    }
}
