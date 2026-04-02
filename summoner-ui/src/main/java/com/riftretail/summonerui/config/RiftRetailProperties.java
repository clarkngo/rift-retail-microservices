package com.riftretail.summonerui.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rift.retail")
public class RiftRetailProperties {

    private String itemServiceUrl = "http://localhost:8081";
    private String stockServiceUrl = "http://localhost:8082";
    private String purchaseServiceUrl = "http://localhost:8083";

    public String getItemServiceUrl() {
        return itemServiceUrl;
    }

    public void setItemServiceUrl(String itemServiceUrl) {
        this.itemServiceUrl = itemServiceUrl;
    }

    public String getStockServiceUrl() {
        return stockServiceUrl;
    }

    public void setStockServiceUrl(String stockServiceUrl) {
        this.stockServiceUrl = stockServiceUrl;
    }

    public String getPurchaseServiceUrl() {
        return purchaseServiceUrl;
    }

    public void setPurchaseServiceUrl(String purchaseServiceUrl) {
        this.purchaseServiceUrl = purchaseServiceUrl;
    }
}
