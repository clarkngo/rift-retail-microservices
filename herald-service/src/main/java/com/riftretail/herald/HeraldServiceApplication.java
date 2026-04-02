package com.riftretail.herald;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HeraldServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(HeraldServiceApplication.class);

    public static void main(String[] args) {
        log.info("Herald Service is Legendary! Tuning into the Arcane Stream...");
        SpringApplication.run(HeraldServiceApplication.class, args);
    }
}
