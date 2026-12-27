package com.dto;

import java.time.LocalDateTime;

public record ScanEventDTO(
        int shipmentId,
        LocalDateTime scanTime,
        String eventType,
        String hubName
) {
}
