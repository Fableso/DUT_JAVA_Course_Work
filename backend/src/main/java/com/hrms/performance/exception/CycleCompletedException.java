package com.hrms.performance.exception;

import java.util.UUID;

public class CycleCompletedException extends RuntimeException {
    public CycleCompletedException(UUID id) {
        super("Evaluation cycle is completed: " + id);
    }
}
