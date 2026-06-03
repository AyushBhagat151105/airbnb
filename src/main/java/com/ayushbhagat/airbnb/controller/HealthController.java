package com.ayushbhagat.airbnb.controller;

import com.ayushbhagat.airbnb.dto.HealthResponse;
import com.ayushbhagat.airbnb.dto.HealthStatus;
import com.ayushbhagat.airbnb.service.HealthCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Application health check endpoints")
public class HealthController {

    private final HealthCheckService healthCheckService;

    @GetMapping
    @Operation(summary = "Full health check", description = "DB, memory, disk, CPU, JVM")
    public ResponseEntity<HealthResponse> health() {
        HealthResponse response = healthCheckService.getFullHealth();
        int status = response.status() == HealthStatus.DOWN ? 503 : 200;
        return ResponseEntity.status(status).body(response);
    }

    @GetMapping("/live")
    @Operation(summary = "Liveness probe", description = "Returns 200 if JVM is running")
    public ResponseEntity<Void> liveness() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/ready")
    @Operation(summary = "Readiness probe", description = "Returns 200 only if DB is reachable")
    public ResponseEntity<String> readiness() {
        HealthResponse response = healthCheckService.getFullHealth();
        boolean dbUp = response.checks().stream()
                .filter(c -> "database".equals(c.component()))
                .anyMatch(c -> c.status() == HealthStatus.UP);
        return dbUp
                ? ResponseEntity.ok("READY")
                : ResponseEntity.status(503).body("NOT READY");
    }
}