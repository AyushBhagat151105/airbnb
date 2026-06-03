package com.ayushbhagat.airbnb.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HealthCheckResult(
        String component,
        HealthStatus status,
        String message,
        Map<String, Object> details,
        long responseTimeMs,
        Instant checkedAt
) {
    public static HealthCheckResult up(String component, Map<String, Object> details, long ms) {
        return new HealthCheckResult(component, HealthStatus.UP, "OK", details, ms, Instant.now());
    }

    public static HealthCheckResult down(String component, String message, long ms) {
        return new HealthCheckResult(component, HealthStatus.DOWN, message, null, ms, Instant.now());
    }

    public static HealthCheckResult degraded(String component, String message, Map<String, Object> details, long ms) {
        return new HealthCheckResult(component, HealthStatus.DEGRADED, message, details, ms, Instant.now());
    }
}