package com.riftretail.purchase.client;

import com.riftretail.purchase.client.dto.RemoteItemDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "item-service", url = "${riftretail.clients.item-url}")
public interface ItemClient {

    @GetMapping("/items/{id}")
    @CircuitBreaker(name = "itemService", fallbackMethod = "itemFallback")
    RemoteItemDTO getItem(@PathVariable("id") long id);

    default RemoteItemDTO itemFallback(long id, Throwable cause) {
        return new RemoteItemDTO(id, "Mystery Relic #" + id, 0, "", "Unknown");
    }
}
