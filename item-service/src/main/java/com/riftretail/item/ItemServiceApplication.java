package com.riftretail.item;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ItemServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(ItemServiceApplication.class);

    public static void main(String[] args) {
        log.info("Initializing Rift Catalog (item-service)... Stock Service is Legendary!");
        SpringApplication.run(ItemServiceApplication.class, args);
    }
}
