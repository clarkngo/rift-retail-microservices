package com.riftretail.stock.web;

import com.riftretail.stock.dto.StockConsumeResult;
import com.riftretail.stock.service.InventoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stock")
public class StockController {

    private final InventoryService inventoryService;

    public StockController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/check")
    public boolean check(@RequestParam("itemId") long itemId) {
        return inventoryService.checkAvailability(itemId);
    }

    @PostMapping("/consume")
    public StockConsumeResult consume(@RequestParam("itemId") long itemId) {
        return new StockConsumeResult(inventoryService.tryConsume(itemId));
    }
}
