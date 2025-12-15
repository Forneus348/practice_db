package com.example.practice_db.service;

import com.example.practice_db.entity.Order;
import com.example.practice_db.entity.OrderItem;
import com.example.practice_db.entity.Product;
import com.example.practice_db.entity.User;
import com.example.practice_db.repository.OrderRepository;
import com.example.practice_db.repository.ProductRepository;
import com.example.practice_db.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductService productService;
    private final OrderItemService orderItemService;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository, ProductService productService,
                        OrderItemService orderItemService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.productService = productService;
        this.orderItemService = orderItemService;
    }

    public List<Order> findAll() {
        try {
            return orderRepository.findAll();
        } catch (Exception exception) {
            System.err.println("Error fetching all orders: " + exception.getMessage());
            return List.of();
        }
    }

    public Order findById(Long id) {
        try {
            return orderRepository.findById(id).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding order by id: " + exception.getMessage());
            return null;
        }
    }

    public List<Order> findByUserId(Long userId) {
        try {
            return orderRepository.findByUserId(userId);
        } catch (Exception exception) {
            System.err.println("Error finding orders by user id: " + exception.getMessage());
            return List.of();
        }
    }

    public List<Order> findByStatus(String status) {
        try {
            return orderRepository.findByStatus(status);
        } catch (Exception exception) {
            System.err.println("Error finding orders by status: " + exception.getMessage());
            return List.of();
        }
    }

    @Transactional
    public Order create(Order order, List<OrderItem> orderItems) {
        try {
            // Проверяем существование пользователя
            User user = userRepository.findById(order.getUser().getId())
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + order.getUser().getId()));

            order.setUser(user);

            // Устанавливаем значения по умолчанию
            if (order.getStatus() == null) {
                order.setStatus("pending");
            }

            if (order.getCreatedAt() == null) {
                order.setCreatedAt(LocalDateTime.now());
            }

            // Проверяем и резервируем товары
            BigDecimal totalAmount = BigDecimal.ZERO;

            for (OrderItem item : orderItems) {
                Product product = productRepository.findById(item.getProduct().getId())
                        .orElseThrow(() -> new RuntimeException("Product not found with id: " + item.getProduct().getId()));

                // Проверяем доступность товара
                if (!productService.checkStockAvailability(product.getId(), item.getQuantity())) {
                    throw new RuntimeException("Insufficient stock for product: " + product.getName());
                }

                // Резервируем товар (уменьшаем количество на складе)
                productService.updateStockQuantity(product.getId(), -item.getQuantity());

                item.setProduct(product);
                item.setUnitPrice(product.getPrice());
                item.setOrder(order);

                totalAmount = totalAmount.add(
                        product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                );
            }

            order.setTotalAmount(totalAmount);

            // Сохраняем заказ
            Order savedOrder = orderRepository.save(order);

            // Сохраняем элементы заказа
            for (OrderItem item : orderItems) {
                item.setOrder(savedOrder);
                orderItemService.create(item);
            }

            savedOrder.setOrderItems(orderItems);
            return savedOrder;

        } catch (Exception exception) {
            System.err.println("Error creating order: " + exception.getMessage());

            // Откатываем резервирование товаров в случае ошибки
            try {
                for (OrderItem item : orderItems) {
                    if (item.getProduct() != null && item.getProduct().getId() != null) {
                        productService.updateStockQuantity(item.getProduct().getId(), item.getQuantity());
                    }
                }
            } catch (Exception rollbackException) {
                System.err.println("Error during rollback: " + rollbackException.getMessage());
            }

            return null;
        }
    }

    public Order delete(Long id) {
        try {
            Optional<Order> optionalOrder = orderRepository.findById(id);
            if (optionalOrder.isEmpty()) {
                return null;
            }

            Order order = optionalOrder.get();

            // Возвращаем товары на склад при удалении заказа
            if (order.getOrderItems() != null) {
                for (OrderItem item : order.getOrderItems()) {
                    if (item.getProduct() != null) {
                        productService.updateStockQuantity(item.getProduct().getId(), item.getQuantity());
                    }
                }
            }

            orderRepository.deleteById(id);
            return order;

        } catch (Exception exception) {
            System.err.println("Error deleting order: " + exception.getMessage());
            return null;
        }
    }

    @Transactional
    public Order update(Long id, Order orderDetails) {
        try {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Order not found with id: " + id));

            // Обновляем только разрешенные поля
            if (orderDetails.getStatus() != null) {
                order.setStatus(orderDetails.getStatus());

                // При отмене заказа возвращаем товары на склад
                if ("cancelled".equals(orderDetails.getStatus()) && !"cancelled".equals(order.getStatus())) {
                    for (OrderItem item : order.getOrderItems()) {
                        if (item.getProduct() != null) {
                            productService.updateStockQuantity(item.getProduct().getId(), item.getQuantity());
                        }
                    }
                }
            }

            if (orderDetails.getShippingAddress() != null) {
                order.setShippingAddress(orderDetails.getShippingAddress());
            }

            if (orderDetails.getComments() != null) {
                order.setComments(orderDetails.getComments());
            }

            return orderRepository.save(order);

        } catch (Exception exception) {
            System.err.println("Error updating order: " + exception.getMessage());
            return null;
        }
    }

    public List<Order> findOrdersByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        try {
            return orderRepository.findAll().stream()
                    .filter(order -> order.getCreatedAt() != null)
                    .filter(order -> !order.getCreatedAt().isBefore(startDate) && !order.getCreatedAt().isAfter(endDate))
                    .toList();
        } catch (Exception exception) {
            System.err.println("Error finding orders by date range: " + exception.getMessage());
            return List.of();
        }
    }

    public BigDecimal calculateTotalRevenue() {
        try {
            return orderRepository.findAll().stream()
                    .filter(order -> "completed".equals(order.getStatus()) || "delivered".equals(order.getStatus()))
                    .map(Order::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } catch (Exception exception) {
            System.err.println("Error calculating total revenue: " + exception.getMessage());
            return BigDecimal.ZERO;
        }
    }
}
