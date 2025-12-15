package com.example.practice_db.controller;

import com.example.practice_db.dto.OrderItemDto;
import com.example.practice_db.entity.OrderItem;
import com.example.practice_db.service.OrderItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/order-items")
public class OrderItemController {

    private final OrderItemService orderItemService;

    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<OrderItem> orderItems = orderItemService.findAll();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), orderItems));
    }

    @GetMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        OrderItem orderItem = orderItemService.findById(id);
        if (orderItem == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order item not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), orderItem));
    }

    @GetMapping(path = "/order/{orderId}")
    public ResponseEntity<Map<String, Object>> findByOrderId(@PathVariable Long orderId) {
        List<OrderItem> orderItems = orderItemService.findByOrderId(orderId);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                orderItems.isEmpty() ? List.of("No order items found for order: " + orderId) : List.of(),
                orderItems
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/product/{productId}")
    public ResponseEntity<Map<String, Object>> findByProductId(@PathVariable Long productId) {
        List<OrderItem> orderItems = orderItemService.findByProductId(productId);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                orderItems.isEmpty() ? List.of("No order items found for product: " + productId) : List.of(),
                orderItems
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/order/{orderId}/product/{productId}")
    public ResponseEntity<Map<String, Object>> findByOrderIdAndProductId(
            @PathVariable Long orderId,
            @PathVariable Long productId
    ) {
        OrderItem orderItem = orderItemService.findByOrderIdAndProductId(orderId, productId);
        if (orderItem == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order item not found for order: " + orderId + " and product: " + productId),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), orderItem));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody OrderItemDto orderItemDto) {
        try {
            // Convert OrderItemDto to OrderItem entity
            OrderItem orderItem = OrderItem.builder()
                    .quantity(orderItemDto.getQuantity())
                    .unitPrice(orderItemDto.getUnitPrice())
                    .build();

            OrderItem createdOrderItem = orderItemService.create(orderItem);
            if (createdOrderItem == null) {
                Map<String, Object> response = createResponse(
                        HttpStatus.BAD_REQUEST.value(),
                        List.of("Failed to create order item"),
                        null
                );
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> response = createResponse(
                    HttpStatus.CREATED.value(),
                    List.of(),
                    createdOrderItem
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Error creating order item: " + e.getMessage()),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable(name = "id") Long id) {
        OrderItem orderItem = orderItemService.findById(id);
        if (orderItem == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order item not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        OrderItem deletedOrderItem = orderItemService.delete(id);
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), deletedOrderItem));
    }

    @PutMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody OrderItemDto orderItemDto
    ) {
        OrderItem existingOrderItem = orderItemService.findById(id);
        if (existingOrderItem == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order item not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert OrderItemDto to OrderItem entity for update
        OrderItem orderItemDetails = OrderItem.builder()
                .quantity(orderItemDto.getQuantity())
                .unitPrice(orderItemDto.getUnitPrice())
                .build();

        OrderItem updatedOrderItem = orderItemService.update(id, orderItemDetails);
        if (updatedOrderItem == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Failed to update order item"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), updatedOrderItem));
    }

    @GetMapping(path = "/statistics/sales")
    public ResponseEntity<Map<String, Object>> getProductSalesStatistics() {
        List<Object[]> statistics = orderItemService.getProductSalesStatistics();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), statistics));
    }

    @GetMapping(path = "/order/{orderId}/total")
    public ResponseEntity<Map<String, Object>> getOrderTotalAmount(@PathVariable Long orderId) {
        Double totalAmount = orderItemService.getOrderTotalAmount(orderId);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                Map.of("totalAmount", totalAmount)
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/product/{productId}/active-check")
    public ResponseEntity<Map<String, Object>> isProductInActiveOrders(@PathVariable Long productId) {
        boolean isInActiveOrders = orderItemService.isProductInActiveOrders(productId);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                Map.of("isInActiveOrders", isInActiveOrders)
        );
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> createResponse(int status, List<String> errors, Object data) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", status);
        response.put("errors", errors);
        response.put("data", data);
        return response;
    }
}