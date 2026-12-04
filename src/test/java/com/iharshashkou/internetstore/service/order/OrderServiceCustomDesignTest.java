package com.iharshashkou.internetstore.service.order;

import com.iharshashkou.internetstore.DTO.order.CreateOrderRequest;
import com.iharshashkou.internetstore.DTO.order.OrderResponse;
import com.iharshashkou.internetstore.entity.Order;
import com.iharshashkou.internetstore.entity.OrderItem;
import com.iharshashkou.internetstore.entity.OrderStatus;
import com.iharshashkou.internetstore.entity.User;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesign;
import com.iharshashkou.internetstore.entity.customDesignEntity.CustomDesignStatus;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceCustomDesignTest extends BaseOrderServiceTest {

    @Test
    void shouldThrowWhenCustomDesignNotFound() {
        Long userId = 1L;
        Long designId = 10L;

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> orderService.createOrderFromCustomDesign(userId, designId, null)
        );

        verify(customDesignRepository)
                .findByIdAndUser_IdForUpdate(designId, userId);

        verifyNoInteractions(
                orderRepository,
                orderItemRepository,
                cartRepository,
                cartItemRepository,
                productRepository,
                userRepository
        );
    }

    @Test
    void shouldThrowWhenCustomDesignIsNotApproved() {
        Long userId = 1L;
        Long designId = 10L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.SUBMITTED)
                .build();

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(java.util.Optional.of(design));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrderFromCustomDesign(userId, designId, null)
        );

        verify(customDesignRepository)
                .findByIdAndUser_IdForUpdate(designId, userId);

        verifyNoInteractions(
                orderRepository,
                orderItemRepository,
                cartRepository,
                cartItemRepository,
                productRepository,
                userRepository
        );
    }

    @Test
    void shouldThrowWhenFinalPriceIsNull() {
        Long userId = 1L;
        Long designId = 10L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(null)
                .build();

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(java.util.Optional.of(design));

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrderFromCustomDesign(userId, designId, null)
        );

        verify(customDesignRepository)
                .findByIdAndUser_IdForUpdate(designId, userId);

        verifyNoInteractions(
                orderRepository,
                orderItemRepository,
                cartRepository,
                cartItemRepository,
                productRepository,
                userRepository
        );
    }

    @Test
    void shouldThrowWhenCustomDesignAlreadyOrdered() {
        Long userId = 1L;
        Long designId = 10L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(new BigDecimal("5500.00"))
                .build();

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(java.util.Optional.of(design));

        when(orderItemRepository.existsByCustomDesign_Id(designId))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> orderService.createOrderFromCustomDesign(userId, designId, null)
        );

        verify(customDesignRepository)
                .findByIdAndUser_IdForUpdate(designId, userId);

        verify(orderItemRepository).existsByCustomDesign_Id(designId);

        verifyNoInteractions(
                orderRepository,
                cartRepository,
                cartItemRepository,
                productRepository,
                userRepository
        );
    }

    @Test
    void shouldCreateOrderFromApprovedCustomDesign() {
        Long userId = 1L;
        Long designId = 10L;

        BigDecimal finalPrice = new BigDecimal("5500.00");

        User user = User.builder()
                .id(userId)
                .build();

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .user(user)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(finalPrice)
                .build();

        CreateOrderRequest request = new CreateOrderRequest(
                " Иван ",
                " +79991234567 ",
                " Москва "
        );

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(Optional.of(design));

        when(orderItemRepository.existsByCustomDesign_Id(designId))
                .thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(100L);
                    return order;
                });

        when(orderItemRepository.findAllByOrder_Id(100L))
                .thenReturn(List.of(
                        OrderItem.builder()
                                .customDesign(design)
                                .productName("Индивидуальный проект №10")
                                .price(finalPrice)
                                .quantity(1)
                                .subtotal(finalPrice)
                                .build()
                ));

        OrderResponse response = orderService.createOrderFromCustomDesign(
                userId,
                designId,
                request
        );

        assertNotNull(response);
        assertEquals(100L, response.id());
        assertEquals("Иван", response.recipientName());
        assertEquals("+79991234567", response.phone());
        assertEquals("Москва", response.deliveryAddress());
        assertEquals(finalPrice, response.totalPrice());
        assertEquals(1, response.items().size());

        assertNull(response.items().get(0).productId());
        assertEquals(designId, response.items().get(0).customDesignId());
        assertEquals(finalPrice, response.items().get(0).price());
        assertEquals(1, response.items().get(0).quantity());

        verify(orderRepository).save(argThat(order ->
                order.getUser().equals(user)
                        && order.getRecipientName().equals("Иван")
                        && order.getPhone().equals("+79991234567")
                        && order.getDeliveryAddress().equals("Москва")
                        && order.getStatus() == OrderStatus.NEW
                        && order.getTotalPrice().equals(finalPrice)
        ));

        verify(orderItemRepository).save(argThat(item ->
                item.getOrder() != null
                        && item.getCustomDesign().equals(design)
                        && item.getProduct() == null
                        && item.getProductName().equals("Индивидуальный проект №10")
                        && item.getPrice().equals(finalPrice)
                        && item.getQuantity() == 1
                        && item.getSubtotal().equals(finalPrice)
        ));
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        Long userId = 1L;
        Long designId = 10L;

        CustomDesign design = CustomDesign.builder()
                .id(designId)
                .status(CustomDesignStatus.APPROVED)
                .finalPrice(new BigDecimal("5500.00"))
                .build();

        when(customDesignRepository.findByIdAndUser_IdForUpdate(designId, userId))
                .thenReturn(Optional.of(design));

        when(orderItemRepository.existsByCustomDesign_Id(designId))
                .thenReturn(false);

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> orderService.createOrderFromCustomDesign(
                        userId,
                        designId,
                        new CreateOrderRequest("Иван", "+79991234567", "Москва")
                )
        );

        verify(userRepository).findById(userId);

        verifyNoInteractions(orderRepository);
        verify(orderItemRepository, never()).save(any(OrderItem.class));
    }
}
