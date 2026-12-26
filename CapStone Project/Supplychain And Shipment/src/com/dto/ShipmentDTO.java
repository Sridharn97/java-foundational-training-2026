package com.dto;

import java.time.LocalDateTime;

public record ShipmentDTO(
        int shipmentId,
        String status,
        String carrierName,
        String receiverPhone,
        LocalDateTime createdDate,
        LocalDateTime expectedDate,
        LocalDateTime deliveredAt,
        boolean overdue
) {
}
