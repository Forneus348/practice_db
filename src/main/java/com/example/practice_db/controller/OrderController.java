package com.example.practice_db.controller;

import com.example.practice_db.dto.OrderDto;
import com.example.practice_db.dto.OrderItemDto;
import com.example.practice_db.entity.Order;
import com.example.practice_db.entity.OrderItem;
import com.example.practice_db.entity.Product;
import com.example.practice_db.entity.User;
import com.example.practice_db.service.OrderService;
import com.example.practice_db.service.ProductService;
import com.example.practice_db.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(path = "api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final ProductService productService;

    public OrderController(OrderService orderService, UserService userService, ProductService productService) {
        this.orderService = orderService;
        this.userService = userService;
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAll() {
        List<Order> orders = orderService.findAll();
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), orders));
    }

    @GetMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> findById(@PathVariable Long id) {
        Order order = orderService.findById(id);
        if (order == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), order));
    }

    @GetMapping(path = "/user/{userId}")
    public ResponseEntity<Map<String, Object>> findByUserId(@PathVariable Long userId) {
        List<Order> orders = orderService.findByUserId(userId);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                orders.isEmpty() ? List.of("No orders found for user: " + userId) : List.of(),
                orders
        );
        return ResponseEntity.ok(response);
    }

    @GetMapping(path = "/status/{status}")
    public ResponseEntity<Map<String, Object>> findByStatus(@PathVariable String status) {
        List<Order> orders = orderService.findByStatus(status);
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                orders.isEmpty() ? List.of("No orders found with status: " + status) : List.of(),
                orders
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody OrderDto orderDto) {
        try {
            // Validate user exists
            User user = userService.findById(orderDto.getUserId());
            if (user == null) {
                Map<String, Object> response = createResponse(
                        HttpStatus.NOT_FOUND.value(),
                        List.of("User not found with id: " + orderDto.getUserId()),
                        null
                );
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            // Convert OrderDto to Order entity
            Order order = Order.builder()
                    .user(user)
                    .status(orderDto.getStatus())
                    .totalAmount(orderDto.getTotalAmount())
                    .shippingAddress(orderDto.getShippingAddress())
                    .comments(orderDto.getComments())
                    .build();

            // Convert OrderItemDto list to OrderItem entities
            List<OrderItem> orderItems = new ArrayList<>();
            for (OrderItemDto itemDto : orderDto.getOrderItems()) {
                // Validate product exists
                Product product = productService.findById(itemDto.getProductId());
                if (product == null) {
                    Map<String, Object> response = createResponse(
                            HttpStatus.NOT_FOUND.value(),
                            List.of("Product not found with id: " + itemDto.getProductId()),
                            null
                    );
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                }

                OrderItem orderItem = OrderItem.builder()
                        .product(product)
                        .quantity(itemDto.getQuantity())
                        .unitPrice(itemDto.getUnitPrice())
                        .build();

                orderItems.add(orderItem);
            }

            Order createdOrder = orderService.create(order, orderItems);
            if (createdOrder == null) {
                Map<String, Object> response = createResponse(
                        HttpStatus.BAD_REQUEST.value(),
                        List.of("Failed to create order"),
                        null
                );
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> response = createResponse(
                    HttpStatus.CREATED.value(),
                    List.of(),
                    createdOrder
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Error creating order: " + e.getMessage()),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable(name = "id") Long id) {
        Order order = orderService.findById(id);
        if (order == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Order deletedOrder = orderService.delete(id);
        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), deletedOrder));
    }

    @PutMapping(path = "{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody OrderDto orderDto
    ) {
        Order existingOrder = orderService.findById(id);
        if (existingOrder == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.NOT_FOUND.value(),
                    List.of("Order not found with id: " + id),
                    null
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert OrderDto to Order entity for update
        Order orderDetails = Order.builder()
                .status(orderDto.getStatus())
                .shippingAddress(orderDto.getShippingAddress())
                .comments(orderDto.getComments())
                .build();

        Order updatedOrder = orderService.update(id, orderDetails);
        if (updatedOrder == null) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Failed to update order"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(createResponse(HttpStatus.OK.value(), List.of(), updatedOrder));
    }

    @GetMapping(path = "/date-range")
    public ResponseEntity<Map<String, Object>> findOrdersByDateRange(
            @RequestParam String start,
            @RequestParam String end
    ) {
        try {
            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);

            List<Order> orders = orderService.findOrdersByDateRange(startDate, endDate);
            Map<String, Object> response = createResponse(
                    HttpStatus.OK.value(),
                    orders.isEmpty() ? List.of("No orders found in date range") : List.of(),
                    orders
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = createResponse(
                    HttpStatus.BAD_REQUEST.value(),
                    List.of("Invalid date format. Use ISO format (e.g., 2024-01-01T00:00:00)"),
                    null
            );
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping(path = "/revenue")
    public ResponseEntity<Map<String, Object>> getTotalRevenue() {
        BigDecimal revenue = orderService.calculateTotalRevenue();
        Map<String, Object> response = createResponse(
                HttpStatus.OK.value(),
                List.of(),
                Map.of("totalRevenue", revenue)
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