package com.elitemedical.backend.controller.api;

import com.elitemedical.backend.dto.Checkout;
import com.elitemedical.backend.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    public OrderService.Receipt checkout(@Valid @RequestBody Checkout request) {
        try {
            return orders.submit(request);
        } catch (DuplicateKeyException concurrentRetry) {
            // The first transaction won the unique request key. Read its committed receipt.
            return orders.submit(request);
        }
    }
}
