package com.riftretail.summonerui;

import com.riftretail.summonerui.config.RiftRetailProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(RiftRetailProperties.class)
public class SummonerUiApplication {

    private static final Logger log = LoggerFactory.getLogger(SummonerUiApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SummonerUiApplication.class, args);
        log.info("Summoner UI is Legendary! Shop cockpit live — open http://localhost:8090");
    }
}
