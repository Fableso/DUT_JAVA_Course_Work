package com.hrms.performance.exception;

import com.hrms.performance.domain.model.CycleType;

public class CycleAlreadyActiveException extends RuntimeException {
    public CycleAlreadyActiveException(CycleType type) {
        super("An active cycle of type " + type + " already exists");
    }
}
