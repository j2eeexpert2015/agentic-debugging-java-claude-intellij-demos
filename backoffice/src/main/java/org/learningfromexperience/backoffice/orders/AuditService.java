package org.learningfromexperience.backoffice.orders;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Records who did what to an order. */
@Service
@Transactional
public class AuditService {

    private final AuditClient client;

    public AuditService(AuditClient client) {
        this.client = client;
    }

    public void recordConfirmation(String orderId) {
        client.send("ORDER_CONFIRMED", orderId);
    }
}
