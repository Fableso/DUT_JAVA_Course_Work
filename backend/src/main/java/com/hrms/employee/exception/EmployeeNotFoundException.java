package com.hrms.employee.exception;

import com.hrms.shared.exception.EntityNotFoundException;

import java.util.UUID;

public class EmployeeNotFoundException extends EntityNotFoundException {

    public EmployeeNotFoundException(UUID id) {
        super("Співробітника не знайдено: " + id);
    }
}
