package com.riftretail.purchase.dto;

import java.time.Instant;

public record PurchaseResponse(long id, long summonerId, long itemId, String itemName, Instant createdAt) {}
