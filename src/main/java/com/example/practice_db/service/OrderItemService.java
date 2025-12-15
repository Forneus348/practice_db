package com.example.practice_db.service;

import com.example.practice_db.entity.OrderItem;
import com.example.practice_db.repository.OrderItemRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    public List<OrderItem> findAll() {
        try {
            return orderItemRepository.findAll();
        } catch (Exception exception) {
            System.err.println("Error fetching all order items: " + exception.getMessage());
            return List.of();
        }
    }

    public OrderItem findById(Long id) {
        try {
            return orderItemRepository.findById(id).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding order item by id: " + exception.getMessage());
            return null;
        }
    }

    public List<OrderItem> findByOrderId(Long orderId) {
        try {
            return orderItemRepository.findByOrderId(orderId);
        } catch (Exception exception) {
            System.err.println("Error finding order items by order id: " + exception.getMessage());
            return List.of();
        }
    }

    public List<OrderItem> findByProductId(Long productId) {
        try {
            return orderItemRepository.findByProductId(productId);
        } catch (Exception exception) {
            System.err.println("Error finding order items by product id: " + exception.getMessage());
            return List.of();
        }
    }

    public OrderItem findByOrderIdAndProductId(Long orderId, Long productId) {
        try {
            return orderItemRepository.findByOrderIdAndProductId(orderId, productId).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding order item by order and product id: " + exception.getMessage());
            return null;
        }
    }

    public OrderItem create(OrderItem orderItem) {
        try {
            // Проверяем, не существует ли уже такого элемента в заказе
            if (orderItem.getOrder() != null && orderItem.getProduct() != null) {
                Optional<OrderItem> existingItem = orderItemRepository.findByOrderIdAndProductId(
                        orderItem.getOrder().getId(),
                        orderItem.getProduct().getId()
                );

                if (existingItem.isPresent()) {
                    // Если существует, обновляем количество
                    OrderItem item = existingItem.get();
                    item.setQuantity(item.getQuantity() + orderItem.getQuantity());
                    return orderItemRepository.save(item);
                }
            }

            return orderItemRepository.save(orderItem);

        } catch (Exception exception) {
            System.err.println("Error creating order item: " + exception.getMessage());
            return null;
        }
    }

    public OrderItem delete(Long id) {
        try {
            Optional<OrderItem> optionalOrderItem = orderItemRepository.findById(id);
            if (optionalOrderItem.isEmpty()) {
                return null;
            }

            OrderItem orderItem = optionalOrderItem.get();
            orderItemRepository.deleteById(id);
            return orderItem;

        } catch (Exception exception) {
            System.err.println("Error deleting order item: " + exception.getMessage());
            return null;
        }
    }

    public OrderItem update(Long id, OrderItem orderItemDetails) {
        try {
            OrderItem orderItem = orderItemRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Order item not found with id: " + id));

            // Обновляем только разрешенные поля
            if (orderItemDetails.getQuantity() != null && orderItemDetails.getQuantity() > 0) {
                orderItem.setQuantity(orderItemDetails.getQuantity());
            }

            if (orderItemDetails.getUnitPrice() != null) {
                orderItem.setUnitPrice(orderItemDetails.getUnitPrice());
            }

            return orderItemRepository.save(orderItem);

        } catch (Exception exception) {
            System.err.println("Error updating order item: " + exception.getMessage());
            return null;
        }
    }

    public List<Object[]> getProductSalesStatistics() {
        try {
            return orderItemRepository.getProductSalesStatistics();
        } catch (Exception exception) {
            System.err.println("Error getting product sales statistics: " + exception.getMessage());
            return List.of();
        }
    }

    public Double getOrderTotalAmount(Long orderId) {
        try {
            return orderItemRepository.getOrderTotalAmount(orderId).orElse(0.0);
        } catch (Exception exception) {
            System.err.println("Error calculating order total amount: " + exception.getMessage());
            return 0.0;
        }
    }

    public boolean isProductInActiveOrders(Long productId) {
        try {
            return orderItemRepository.isProductInActiveOrders(productId);
        } catch (Exception exception) {
            System.err.println("Error checking if product is in active orders: " + exception.getMessage());
            return false;
        }
    }
}
