package com.riftretail.herald.stream;

import com.riftretail.common.events.PurchaseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class PurchaseAnnouncementListener {

    private static final Logger log = LoggerFactory.getLogger(PurchaseAnnouncementListener.class);

    @KafkaListener(topics = "purchase-topic")
    public void onPurchase(PurchaseEvent event) {
        log.info(
                "ANNOUNCEMENT: Summoner {} has acquired [{}]!",
                event.summonerId(),
                event.itemName());
    }
}
