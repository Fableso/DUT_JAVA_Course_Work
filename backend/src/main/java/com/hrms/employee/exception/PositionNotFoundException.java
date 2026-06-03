package com.hrms.employee.exception;

import com.hrms.shared.exception.EntityNotFoundException;

import java.util.UUID;

public class PositionNotFoundException extends EntityNotFoundException {

    public PositionNotFoundException(UUID id) {
        super("Position not found with id: " + id);
    }
}
