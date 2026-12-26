package com.dto;

import java.time.LocalDateTime;

public record ExceptionCaseDTO(
        int caseId,
        int shipmentId,
        String reason,
        LocalDateTime openedAt,
        String shipmentStatus,
        int hoursOpen
) {
}
