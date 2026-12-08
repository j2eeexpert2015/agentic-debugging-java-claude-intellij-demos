package org.learningfromexperience.backoffice.orders;

public record OrderView(String id, String customer, String productCode, int quantity, String deliveryNote,
                        boolean confirmed) {

    static OrderView of(BackOfficeOrder order) {
        return new OrderView(order.getId(), order.getCustomer(), order.getProductCode(), order.getQuantity(),
                order.getDeliveryNote(), order.isConfirmed());
    }
}
