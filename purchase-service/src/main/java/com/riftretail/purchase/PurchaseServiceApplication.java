package com.riftretail.purchase;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(basePackages = "com.riftretail.purchase.client")
public class PurchaseServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(PurchaseServiceApplication.class);

    public static void main(String[] args) {
        log.info("Initializing Rift Gateway checkout lane (purchase-service)... Legendary!");
        SpringApplication.run(PurchaseServiceApplication.class, args);
    }
}
