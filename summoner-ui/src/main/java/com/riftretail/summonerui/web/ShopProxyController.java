package com.riftretail.summonerui.web;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@RestController
@RequestMapping("/api")
public class ShopProxyController {

    private final RestClient itemServiceClient;
    private final RestClient stockServiceClient;
    private final RestClient purchaseServiceClient;

    public ShopProxyController(
            @Qualifier("itemServiceClient") RestClient itemServiceClient,
            @Qualifier("stockServiceClient") RestClient stockServiceClient,
            @Qualifier("purchaseServiceClient") RestClient purchaseServiceClient) {
        this.itemServiceClient = itemServiceClient;
        this.stockServiceClient = stockServiceClient;
        this.purchaseServiceClient = purchaseServiceClient;
    }

    @GetMapping("/items")
    public ResponseEntity<String> listItems() {
        return forward(() -> itemServiceClient.get().uri("/items").retrieve().toEntity(String.class), "item-service");
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<String> getItem(@PathVariable long id) {
        return forward(
                () -> itemServiceClient.get().uri("/items/{id}", id).retrieve().toEntity(String.class),
                "item-service");
    }

    @GetMapping("/stock/check")
    public ResponseEntity<String> checkStock(@RequestParam("itemId") long itemId) {
        return forward(
                () -> stockServiceClient
                        .get()
                        .uri(uriBuilder -> uriBuilder.path("/stock/check").queryParam("itemId", itemId).build())
                        .retrieve()
                        .toEntity(String.class),
                "stock-service");
    }

    @PostMapping(value = "/purchases", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> purchase(@RequestBody String body) {
        return forward(
                () -> purchaseServiceClient
                        .post()
                        .uri("/purchases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .toEntity(String.class),
                "purchase-service");
    }

    private static ResponseEntity<String> forward(
            java.util.concurrent.Callable<ResponseEntity<String>> call, String downstream) {
        try {
            return call.call();
        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            String msg =
                    "{\"error\":\"Cannot reach %s — is it running? (%s)\"}"
                            .formatted(downstream, e.getMessage() == null ? "connection failed" : e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).contentType(MediaType.APPLICATION_JSON).body(msg);
        } catch (Exception e) {
            String msg = "{\"error\":\"Proxy error: " + escapeJson(e.getMessage()) + "\"}";
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).contentType(MediaType.APPLICATION_JSON).body(msg);
        }
    }

    private static String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
