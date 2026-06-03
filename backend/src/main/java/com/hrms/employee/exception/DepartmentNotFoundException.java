package com.hrms.employee.exception;

import com.hrms.shared.exception.EntityNotFoundException;

import java.util.UUID;

public class DepartmentNotFoundException extends EntityNotFoundException {

    public DepartmentNotFoundException(UUID id) {
        super("Department not found with id: " + id);
    }
}
