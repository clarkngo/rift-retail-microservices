package com.riftretail.stock.config;

import com.riftretail.stock.domain.Stock;
import com.riftretail.stock.repo.StockRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final StockRepository stockRepository;

    public DataInitializer(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void run(String... args) {
        if (stockRepository.count() > 0) {
            log.info("Inventory already loaded — Shopkeeper stands ready.");
            return;
        }
        List<Stock> rows =
                List.of(stock(1L, 50), stock(2L, 50), stock(3L, 50), stock(4L, 50), stock(5L, 50));
        stockRepository.saveAll(rows);
        log.info("Seeded stock for item IDs 1–5 — Wild Rift supply lines are open!");
    }

    private static Stock stock(long itemId, int quantity) {
        Stock s = new Stock();
        s.setItemId(itemId);
        s.setQuantity(quantity);
        return s;
    }
}
