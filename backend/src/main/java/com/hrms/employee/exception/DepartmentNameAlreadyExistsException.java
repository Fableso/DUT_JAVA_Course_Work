package com.hrms.employee.exception;

public class DepartmentNameAlreadyExistsException extends RuntimeException {

    public DepartmentNameAlreadyExistsException(String name) {
        super("Department with name '" + name + "' already exists");
    }
}
