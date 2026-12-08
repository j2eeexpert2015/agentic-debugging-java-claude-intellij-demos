package org.learningfromexperience.backoffice.orders;

import org.learningfromexperience.backoffice.web.ConflictException;
import org.learningfromexperience.backoffice.web.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Stock that is free for orders, per product code. */
@Service
public class StockService {

    private final StockItemRepository stock;

    public StockService(StockItemRepository stock) {
        this.stock = stock;
    }

    @Transactional(readOnly = true)
    public int available(String productCode) {
        return item(productCode).getAvailable();
    }

    /** Takes stock out, or gives it back, when the quantity of an order changes. */
    @Transactional
    public void adjustForQuantityChange(String productCode, int oldQuantity, int newQuantity) {
        StockItem item = item(productCode);
        if (newQuantity > item.getAvailable() + oldQuantity) {
            throw new ConflictException("Not enough stock of " + productCode);
        }
        item.setAvailable(item.getAvailable() - newQuantity);
    }

    private StockItem item(String productCode) {
        return stock.findById(productCode).orElseThrow(() -> new NotFoundException("Unknown product " + productCode));
    }
}
