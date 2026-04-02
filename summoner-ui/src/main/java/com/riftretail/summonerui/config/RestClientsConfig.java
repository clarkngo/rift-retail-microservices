package com.riftretail.summonerui.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientsConfig {

    @Bean
    RestClient itemServiceClient(RiftRetailProperties props) {
        return RestClient.create(props.getItemServiceUrl());
    }

    @Bean
    RestClient stockServiceClient(RiftRetailProperties props) {
        return RestClient.create(props.getStockServiceUrl());
    }

    @Bean
    RestClient purchaseServiceClient(RiftRetailProperties props) {
        return RestClient.create(props.getPurchaseServiceUrl());
    }
}
