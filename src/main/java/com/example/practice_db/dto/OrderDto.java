package com.example.practice_db.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    @Null(message = "Order ID should not be provided for creation")
    private Long id;

    @NotNull(message = "User ID is required")
    private Long userId;

    @Pattern(regexp = "pending|paid|shipped|delivered|cancelled",
            message = "Status must be one of: pending, paid, shipped, delivered, cancelled")
    private String status;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.01", message = "Total amount must be greater than 0")
    private BigDecimal totalAmount;

    @Null(message = "Creation date should not be provided")
    private LocalDateTime createdAt;

    @NotBlank(message = "Shipping address is required")
    @Size(min = 10, max = 500, message = "Shipping address must be between 10 and 500 characters")
    private String shippingAddress;

    @Size(max = 1000, message = "Comments cannot exceed 1000 characters")
    private String comments;

    @NotNull(message = "Order items are required")
    @Size(min = 1, message = "Order must contain at least one item")
    private List<OrderItemDto> orderItems;
}
