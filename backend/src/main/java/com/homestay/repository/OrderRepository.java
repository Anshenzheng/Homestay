package com.homestay.repository;

import com.homestay.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Page<Order> findByUserId(Long userId, Pageable pageable);
    
    Page<Order> findByHostId(Long hostId, Pageable pageable);
    
    Page<Order> findByUserIdAndStatus(Long userId, Order.OrderStatus status, Pageable pageable);
    
    Page<Order> findByHostIdAndStatus(Long hostId, Order.OrderStatus status, Pageable pageable);
    
    @Query("SELECT o FROM Order o WHERE o.roomId = :roomId AND o.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN')")
    List<Order> findActiveOrdersByRoomId(Long roomId);
}
