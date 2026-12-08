package org.learningfromexperience.backoffice.orders;

import org.learningfromexperience.backoffice.web.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** What the customer service team can do with an order: change its delivery note or quantity, confirm it. */
@Service
public class OrderAdminService {

    private static final Logger log = LoggerFactory.getLogger(OrderAdminService.class);
    private static final int MAX_NOTE_LENGTH = 120;

    private final BackOfficeOrderRepository orders;
    private final StockService stock;
    private final AuditService audit;

    public OrderAdminService(BackOfficeOrderRepository orders, StockService stock, AuditService audit) {
        this.orders = orders;
        this.stock = stock;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public OrderView get(String orderId) {
        return OrderView.of(order(orderId));
    }

    @Transactional
    public OrderView updateDeliveryNote(String orderId, String note) {
        BackOfficeOrder order = order(orderId);
        String acceptedNote = note == null ? "" : note.strip();
        if (acceptedNote.length() > MAX_NOTE_LENGTH) {
            throw new IllegalArgumentException("A delivery note can have at most " + MAX_NOTE_LENGTH + " characters");
        }
        orders.save(order);
        return new OrderView(order.getId(), order.getCustomer(), order.getProductCode(), order.getQuantity(),
                acceptedNote, order.isConfirmed());
    }

    @Transactional
    public OrderView changeQuantity(String orderId, int quantity) {
        if (quantity < 1) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
        BackOfficeOrder order = order(orderId);
        stock.adjustForQuantityChange(order.getProductCode(), order.getQuantity(), quantity);
        order.setQuantity(quantity);
        return OrderView.of(order);
    }

    @Transactional
    public OrderView confirm(String orderId) {
        BackOfficeOrder order = order(orderId);
        order.confirm();
        try {
            audit.recordConfirmation(orderId);
        } catch (AuditUnavailableException e) {
            log.warn("Order {} confirmed without an audit entry: {}", orderId, e.getMessage());
        }
        return OrderView.of(order);
    }

    private BackOfficeOrder order(String orderId) {
        return orders.findById(orderId).orElseThrow(() -> new NotFoundException("Unknown order " + orderId));
    }
}
