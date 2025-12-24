package com.example.practice_db.controller;

import com.example.practice_db.dto.OrderItemDto;
import com.example.practice_db.service.OrderItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order-items")
@RequiredArgsConstructor
public class OrderItemController {

    private final OrderItemService orderItemService;

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrderItems() {
        List<OrderItemDto> orderItems = orderItemService.getAllOrderItems();
        Map<String, Object> response = createResponse(200, Collections.emptyList(), orderItems);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderItemById(@PathVariable Long id) {
        OrderItemDto orderItem = orderItemService.getOrderItemById(id);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), orderItem);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrderItem(@Valid @RequestBody OrderItemDto orderItemDto) {
        OrderItemDto createdOrderItem = orderItemService.createOrderItem(orderItemDto);
        Map<String, Object> response = createResponse(201, Collections.emptyList(), createdOrderItem);
        return ResponseEntity.status(201).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOrderItem(@PathVariable Long id, @Valid @RequestBody OrderItemDto orderItemDto) {
        OrderItemDto updatedOrderItem = orderItemService.updateOrderItem(id, orderItemDto);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), updatedOrderItem);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrderItem(@PathVariable Long id) {
        orderItemService.deleteOrderItem(id);
        Map<String, Object> response = createResponse(200, Collections.emptyList(), "OrderItem deleted successfully");
        return ResponseEntity.ok(response);
    }
}