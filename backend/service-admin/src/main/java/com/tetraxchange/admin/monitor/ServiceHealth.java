package com.tetraxchange.admin.monitor;

import java.time.Instant;

public record ServiceHealth(String serviceName, int registeredInstanceCount,
        int healthyInstanceCount, String availabilityStatus, Instant lastCheckedAt,
        String probeNote) {}