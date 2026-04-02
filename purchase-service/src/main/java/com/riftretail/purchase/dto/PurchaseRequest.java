package com.riftretail.purchase.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PurchaseRequest(
        @NotNull @Positive Long summonerId, @NotNull @Positive Long itemId) {}
