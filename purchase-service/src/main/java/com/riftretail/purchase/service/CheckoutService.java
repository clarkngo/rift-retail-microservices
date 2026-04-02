package com.riftretail.purchase.service;

import com.riftretail.common.events.PurchaseEvent;
import com.riftretail.purchase.client.ItemClient;
import com.riftretail.purchase.client.StockClient;
import com.riftretail.purchase.client.dto.RemoteItemDTO;
import com.riftretail.purchase.client.dto.RemoteStockConsumeResult;
import com.riftretail.purchase.domain.Purchase;
import com.riftretail.purchase.dto.PurchaseRequest;
import com.riftretail.purchase.dto.PurchaseResponse;
import com.riftretail.purchase.repo.PurchaseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);
    private static final String PURCHASE_TOPIC = "purchase-topic";
    private static final String STOCK_DENIED = "Not Enough Gold/Stock";

    private final StockClient stockClient;
    private final ItemClient itemClient;
    private final PurchaseRepository purchaseRepository;
    private final KafkaTemplate<String, PurchaseEvent> kafkaTemplate;

    public CheckoutService(
            StockClient stockClient,
            ItemClient itemClient,
            PurchaseRepository purchaseRepository,
            KafkaTemplate<String, PurchaseEvent> kafkaTemplate) {
        this.stockClient = stockClient;
        this.itemClient = itemClient;
        this.purchaseRepository = purchaseRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public PurchaseResponse complete(PurchaseRequest request) {
        long itemId = request.itemId();
        Boolean available = stockClient.checkStock(itemId);
        if (available == null || !available) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, STOCK_DENIED);
        }
        RemoteStockConsumeResult consumed = stockClient.consumeStock(itemId);
        if (consumed == null || !consumed.success()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, STOCK_DENIED);
        }
        RemoteItemDTO item = itemClient.getItem(itemId);
        Purchase row = new Purchase();
        row.setSummonerId(request.summonerId());
        row.setItemId(itemId);
        row.setItemName(item.name());
        Purchase saved = purchaseRepository.save(row);

        PurchaseEvent event = new PurchaseEvent(saved.getSummonerId(), saved.getItemId(), saved.getItemName());
        kafkaTemplate.send(PURCHASE_TOPIC, String.valueOf(saved.getSummonerId()), event)
                .whenComplete((r, ex) -> {
                    if (ex != null) {
                        log.warn("Arcane Stream hiccup — could not announce purchase: {}", ex.getMessage());
                    } else {
                        log.info("PurchaseEvent dispatched to {} — Herald incoming!", PURCHASE_TOPIC);
                    }
                });

        return new PurchaseResponse(
                saved.getId(), saved.getSummonerId(), saved.getItemId(), saved.getItemName(), saved.getCreatedAt());
    }
}
