package com.hrms.employee.exception;

public class EmployeeEmailAlreadyExistsException extends RuntimeException {

    public EmployeeEmailAlreadyExistsException(String email) {
        super("Співробітник з email '" + email + "' вже існує в системі");
    }
}
