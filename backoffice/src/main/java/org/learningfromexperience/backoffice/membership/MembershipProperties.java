package org.learningfromexperience.backoffice.membership;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("membership")
public record MembershipProperties(List<Tier> tiers) {

    public record Tier(String name, int minimumPoints) {
    }
}
