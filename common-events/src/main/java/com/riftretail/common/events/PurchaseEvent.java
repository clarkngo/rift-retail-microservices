package com.riftretail.common.events;

/**
 * Emitted on the Arcane Stream when a Summoner completes a purchase.
 */
public record PurchaseEvent(long summonerId, long itemId, String itemName) {}
