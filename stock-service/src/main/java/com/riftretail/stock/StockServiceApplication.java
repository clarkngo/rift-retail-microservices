package com.riftretail.stock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StockServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(StockServiceApplication.class);

    public static void main(String[] args) {
        log.info("Stock Service is Legendary! Initializing the Shopkeeper's ledger...");
        SpringApplication.run(StockServiceApplication.class, args);
    }
}
