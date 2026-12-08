package org.learningfromexperience.backoffice.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "backoffice_order")
public class BackOfficeOrder {

    @Id
    private String id;
    private String customer;
    private String productCode;
    private int quantity;
    private String deliveryNote;
    private boolean confirmed;

    protected BackOfficeOrder() {
    }

    public BackOfficeOrder(String id, String customer, String productCode, int quantity, String deliveryNote) {
        this.id = id;
        this.customer = customer;
        this.productCode = productCode;
        this.quantity = quantity;
        this.deliveryNote = deliveryNote;
    }

    public String getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDeliveryNote() {
        return deliveryNote;
    }

    public void setDeliveryNote(String deliveryNote) {
        this.deliveryNote = deliveryNote;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public void confirm() {
        this.confirmed = true;
    }
}
