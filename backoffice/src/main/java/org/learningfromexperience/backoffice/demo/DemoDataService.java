package org.learningfromexperience.backoffice.demo;

import org.learningfromexperience.backoffice.orders.BackOfficeOrder;
import org.learningfromexperience.backoffice.orders.BackOfficeOrderRepository;
import org.learningfromexperience.backoffice.orders.StockItem;
import org.learningfromexperience.backoffice.orders.StockItemRepository;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Puts the back office into the same known state: three orders, the stock of their products, and no cached prices.
 * Used at start-up and by the "Reset demo data" button.
 */
@Service
public class DemoDataService {

    private final BackOfficeOrderRepository orders;
    private final StockItemRepository stock;
    private final CacheManager caches;
    private volatile boolean loaded;

    public DemoDataService(BackOfficeOrderRepository orders, StockItemRepository stock, CacheManager caches) {
        this.orders = orders;
        this.stock = stock;
        this.caches = caches;
    }

    @Transactional
    public synchronized void reset() {
        orders.deleteAllInBatch();
        stock.deleteAllInBatch();
        stock.saveAll(List.of(
                new StockItem("SKU-208", 10),
                new StockItem("SKU-310", 85)));
        orders.saveAll(List.of(
                new BackOfficeOrder("ORD-1001", "Asha Verma", "SKU-310", 1, "Leave with the security desk"),
                new BackOfficeOrder("ORD-1002", "Ravi Kumar", "SKU-208", 2, ""),
                new BackOfficeOrder("ORD-1003", "Asha Verma", "SKU-208", 1, "")));
        caches.getCacheNames().forEach(name -> caches.getCache(name).clear());
        loaded = true;
    }

    public boolean isLoaded() {
        return loaded;
    }
}
