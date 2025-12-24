package com.example.practice_db.controller;

import com.example.practice_db.dto.OrderDto;
import com.example.practice_db.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        List<OrderDto> orders = orderService.getAllOrders();
        Map<String, Object> response = createResponse(200, Collections.emptyList(), orders);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        OrderDto order = orderService.getOrderById(id);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), order);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@Valid @RequestBody OrderDto orderDto) {
        OrderDto createdOrder = orderService.createOrder(orderDto);
        Map<String, Object> response = createResponse(201, Collections.emptyList(), createdOrder);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOrder(@PathVariable Long id, @Valid @RequestBody OrderDto orderDto) {
        OrderDto updatedOrder = orderService.updateOrder(id, orderDto);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), updatedOrder);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), "Order deleted successfully");
        return ResponseEntity.ok(response);
    }
}