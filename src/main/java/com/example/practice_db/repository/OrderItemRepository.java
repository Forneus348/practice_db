package com.example.practice_db.repository;

import com.example.practice_db.entity.Order;
import com.example.practice_db.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByProductId(Long productId);

    Optional<OrderItem> findByOrderIdAndProductId(Long orderId, Long productId);

    @Query("SELECT oi.product.id, SUM(oi.quantity) FROM OrderItem oi GROUP BY oi.product.id ORDER BY SUM(oi.quantity) DESC")
    List<Object[]> getProductSalesStatistics();

    @Query("SELECT SUM(oi.quantity * oi.unitPrice) FROM OrderItem oi WHERE oi.order.id = :orderId")
    Optional<Double> getOrderTotalAmount(@Param("orderId") Long orderId);

    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi JOIN oi.order o WHERE oi.product.id = :productId AND o.status NOT IN ('cancelled', 'delivered')")
    boolean isProductInActiveOrders(@Param("productId") Long productId);

    @Query("SELECT DISTINCT oi.order FROM OrderItem oi WHERE oi.product.category = :category")
    List<Order> findOrdersByProductCategory(@Param("category") String category);
}
