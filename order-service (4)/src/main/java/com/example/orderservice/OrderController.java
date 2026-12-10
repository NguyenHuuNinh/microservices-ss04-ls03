package com.example.orderservice;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/getProduct/{productId}")
    public ResponseEntity<ProductDTO> getProduct(@PathVariable String productId) {
        return ResponseEntity.ok(orderService.getProductFromProductService(productId));
    }
}