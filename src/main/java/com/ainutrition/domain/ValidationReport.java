package com.ainutrition.domain;

import java.util.List;

public record ValidationReport(
        boolean allowed,
        boolean requiresSafeMode,
        List<String> violations,
        List<String> warnings
) {
}
