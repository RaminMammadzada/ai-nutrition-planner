package com.ainutrition.domain;

import java.time.Instant;
import java.util.List;

public record SafetyEvent(
        String requestId,
        String userId,
        List<String> flags,
        boolean blocked,
        Instant createdAt
) {
}
