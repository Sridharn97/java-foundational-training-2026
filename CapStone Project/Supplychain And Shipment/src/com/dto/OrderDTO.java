package com.dto;

import java.time.LocalDateTime;

public record OrderDTO(
        int orderId,
        String itemName,
        boolean fragile,
        double weight,
        LocalDateTime orderDate,
        int shipmentId,
        String status,
        double charge
) {
}
