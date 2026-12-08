package org.learningfromexperience.backoffice.orders;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Sends events to the company's audit service. */
@Component
public class AuditClient {

    private final String endpoint;

    public AuditClient(@Value("${audit.endpoint:}") String endpoint) {
        this.endpoint = endpoint;
    }

    public void send(String event, String orderId) {
        if (endpoint.isBlank()) {
            throw new AuditUnavailableException("The audit service is not reachable");
        }
        // The HTTP call to the audit service goes here once it is set up for this environment.
    }
}
