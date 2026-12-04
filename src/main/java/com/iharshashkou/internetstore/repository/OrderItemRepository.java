package com.iharshashkou.internetstore.repository;

import com.iharshashkou.internetstore.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findAllByOrder_Id(Long orderId);

    boolean existsByCustomDesign_Id(Long customDesignId);
}
