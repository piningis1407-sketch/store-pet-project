package com.iharshashkou.internetstore.DTO.order;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        Long customDesignId,
        String productName,
        BigDecimal price,
        Integer quantity,
        BigDecimal subtotal
) {}
