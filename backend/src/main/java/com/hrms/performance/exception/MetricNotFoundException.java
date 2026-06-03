package com.hrms.performance.exception;

import java.util.UUID;

public class MetricNotFoundException extends RuntimeException {
    public MetricNotFoundException(UUID id) {
        super("Employee metric not found: " + id);
    }
}
