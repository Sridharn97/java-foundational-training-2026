package com.dto;

import java.time.LocalDateTime;

public record ActiveShipmentsDTO(
        int shipmentId,
        String status,
        String carrierName,
        LocalDateTime expectedDate,
        boolean overdue,
        String lastHub
) {
}
