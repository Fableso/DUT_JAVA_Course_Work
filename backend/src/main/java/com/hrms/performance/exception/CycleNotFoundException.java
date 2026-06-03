package com.hrms.performance.exception;

import java.util.UUID;

public class CycleNotFoundException extends RuntimeException {
    public CycleNotFoundException(UUID id) {
        super("Evaluation cycle not found: " + id);
    }
}
