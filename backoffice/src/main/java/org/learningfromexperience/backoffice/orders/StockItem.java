package org.learningfromexperience.backoffice.orders;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_item")
public class StockItem {

    @Id
    private String productCode;
    private int available;

    protected StockItem() {
    }

    public StockItem(String productCode, int available) {
        this.productCode = productCode;
        this.available = available;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getAvailable() {
        return available;
    }

    public void setAvailable(int available) {
        this.available = available;
    }
}
