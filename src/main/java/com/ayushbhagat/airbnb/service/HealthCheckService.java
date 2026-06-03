package com.ayushbhagat.airbnb.service;

import com.ayushbhagat.airbnb.dto.HealthCheckResult;
import com.ayushbhagat.airbnb.dto.HealthResponse;
import com.ayushbhagat.airbnb.dto.HealthStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.version:1.0.0}")
    private String appVersion;

    @Value("${app.environment:local}")
    private String environment;

    public HealthResponse getFullHealth() {
        long start = System.currentTimeMillis();
        List<HealthCheckResult> checks = new ArrayList<>();

        checks.add(checkDatabase());
        checks.add(checkMemory());
        checks.add(checkDiskSpace());
        checks.add(checkCpu());
        checks.add(checkJvm());

        long total = System.currentTimeMillis() - start;

        HealthStatus overall = checks.stream()
                .map(HealthCheckResult::status)
                .reduce(HealthStatus.UP, (a, b) -> {
                    if (a == HealthStatus.DOWN || b == HealthStatus.DOWN) return HealthStatus.DOWN;
                    if (a == HealthStatus.DEGRADED || b == HealthStatus.DEGRADED) return HealthStatus.DEGRADED;
                    return HealthStatus.UP;
                });

        return new HealthResponse(overall, appVersion, environment, Instant.now(), total, checks);
    }

    private HealthCheckResult checkDatabase() {
        long start = System.currentTimeMillis();
        try {
            String dbVersion = jdbcTemplate.queryForObject("SELECT version()", String.class);
            Integer connCount = jdbcTemplate.queryForObject(
                    "SELECT count(*) FROM pg_stat_activity WHERE state = 'active'", Integer.class
            );
            long ms = System.currentTimeMillis() - start;
            return HealthCheckResult.up("database", Map.of(
                    "type", "PostgreSQL",
                    "version", dbVersion != null ? dbVersion.split(" ")[1] : "unknown",
                    "activeConnections", connCount != null ? connCount : 0,
                    "queryTimeMs", ms
            ), ms);
        } catch (Exception ex) {
            log.error("DB health check failed", ex);
            return HealthCheckResult.down("database",
                    "Cannot reach database: " + ex.getMessage(),
                    System.currentTimeMillis() - start);
        }
    }

    private HealthCheckResult checkMemory() {
        long start = System.currentTimeMillis();
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();

        long heapUsed      = mem.getHeapMemoryUsage().getUsed();
        long heapMax       = mem.getHeapMemoryUsage().getMax();
        long heapCommitted = mem.getHeapMemoryUsage().getCommitted();
        double heapPct     = heapMax > 0 ? (double) heapUsed / heapMax * 100 : 0;
        long nonHeapUsed   = mem.getNonHeapMemoryUsage().getUsed();

        Map<String, Object> details = Map.of(
                "heapUsedMB",      toMB(heapUsed),
                "heapMaxMB",       toMB(heapMax),
                "heapCommittedMB", toMB(heapCommitted),
                "heapUsagePct",    String.format("%.1f%%", heapPct),
                "nonHeapUsedMB",   toMB(nonHeapUsed)
        );

        long ms = System.currentTimeMillis() - start;
        if (heapPct > 90) return HealthCheckResult.down("memory", "Heap > 90% used", ms);
        if (heapPct > 75) return HealthCheckResult.degraded("memory", "Heap > 75% used", details, ms);
        return HealthCheckResult.up("memory", details, ms);
    }

    private HealthCheckResult checkDiskSpace() {
        long start = System.currentTimeMillis();
        File root = new File("/");

        long total    = root.getTotalSpace();
        long free     = root.getFreeSpace();
        long used     = total - free;
        double usedPct = total > 0 ? (double) used / total * 100 : 0;

        Map<String, Object> details = Map.of(
                "totalGB", toGB(total),
                "usedGB",  toGB(used),
                "freeGB",  toGB(free),
                "usedPct", String.format("%.1f%%", usedPct)
        );

        long ms = System.currentTimeMillis() - start;
        if (usedPct > 95) return HealthCheckResult.down("disk", "Disk > 95% full", ms);
        if (usedPct > 80) return HealthCheckResult.degraded("disk", "Disk > 80% full", details, ms);
        return HealthCheckResult.up("disk", details, ms);
    }

    private HealthCheckResult checkCpu() {
        long start = System.currentTimeMillis();
        OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();

        double load    = os.getSystemLoadAverage();
        int processors = os.getAvailableProcessors();

        Map<String, Object> details = Map.of(
                "availableProcessors", processors,
                "systemLoadAverage",   load >= 0 ? String.format("%.2f", load) : "unavailable",
                "arch",                os.getArch(),
                "osName",              os.getName()
        );

        long ms = System.currentTimeMillis() - start;
        if (load > processors) return HealthCheckResult.degraded("cpu", "High CPU load", details, ms);
        return HealthCheckResult.up("cpu", details, ms);
    }

    private HealthCheckResult checkJvm() {
        long start = System.currentTimeMillis();

        Map<String, Object> details = Map.of(
                "javaVersion",         System.getProperty("java.version"),
                "javaVendor",          System.getProperty("java.vendor"),
                "jvmName",             ManagementFactory.getRuntimeMXBean().getVmName(),
                "uptimeSeconds",       ManagementFactory.getRuntimeMXBean().getUptime() / 1000,
                "availableProcessors", Runtime.getRuntime().availableProcessors(),
                "pid",                 ProcessHandle.current().pid()
        );

        return HealthCheckResult.up("jvm", details, System.currentTimeMillis() - start);
    }

    private long toMB(long bytes) { return bytes / (1024 * 1024); }
    private long toGB(long bytes) { return bytes / (1024 * 1024 * 1024); }
}