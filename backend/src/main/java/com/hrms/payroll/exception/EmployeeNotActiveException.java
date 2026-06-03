package com.hrms.payroll.exception;

import com.hrms.shared.exception.EntityNotFoundException;

import java.util.UUID;

public class EmployeeNotActiveException extends RuntimeException {

    public EmployeeNotActiveException(UUID employeeId) {
        super("Employee " + employeeId + " is not active and cannot have salary set");
    }
}
