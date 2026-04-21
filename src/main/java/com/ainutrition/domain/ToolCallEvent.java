package com.ainutrition.domain;

import java.time.Instant;

public record ToolCallEvent(
        String requestId,
        String toolName,
        long latencyMs,
        String status,
        Instant createdAt
) {
}
