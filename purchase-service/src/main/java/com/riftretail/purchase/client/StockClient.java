package com.riftretail.purchase.client;

import com.riftretail.purchase.client.dto.RemoteStockConsumeResult;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "stock-service", url = "${riftretail.clients.stock-url}")
public interface StockClient {

    @GetMapping("/stock/check")
    @CircuitBreaker(name = "stockService")
    Boolean checkStock(@RequestParam("itemId") long itemId);

    @PostMapping("/stock/consume")
    @CircuitBreaker(name = "stockService")
    RemoteStockConsumeResult consumeStock(@RequestParam("itemId") long itemId);
}
