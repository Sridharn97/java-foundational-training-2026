package com.dto;

public record OrderResultDTO(
        int orderId,
        int shipmentId,
        double charge
) {
}
