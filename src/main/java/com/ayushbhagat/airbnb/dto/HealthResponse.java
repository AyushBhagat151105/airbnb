package com.ayushbhagat.airbnb.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record HealthResponse(
        HealthStatus status,
        String version,
        String environment,
        Instant timestamp,
        long totalResponseTimeMs,
        List<HealthCheckResult> checks
) {}