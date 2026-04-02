package com.riftretail.stock.service;

import com.riftretail.stock.domain.Stock;
import com.riftretail.stock.repo.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final StockRepository stockRepository;

    public InventoryService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    public boolean checkAvailability(long itemId) {
        return stockRepository.findByItemId(itemId).map(s -> s.getQuantity() > 0).orElse(false);
    }

    @Transactional
    public boolean tryConsume(long itemId) {
        Stock row = stockRepository.findByItemId(itemId).orElse(null);
        if (row == null || row.getQuantity() <= 0) {
            return false;
        }
        row.setQuantity(row.getQuantity() - 1);
        return true;
    }
}
