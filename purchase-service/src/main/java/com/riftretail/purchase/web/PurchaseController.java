package com.riftretail.purchase.web;

import com.riftretail.purchase.dto.PurchaseRequest;
import com.riftretail.purchase.dto.PurchaseResponse;
import com.riftretail.purchase.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/purchases")
public class PurchaseController {

    private final CheckoutService checkoutService;

    public PurchaseController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping
    public PurchaseResponse purchase(@Valid @RequestBody PurchaseRequest body) {
        return checkoutService.complete(body);
    }
}
