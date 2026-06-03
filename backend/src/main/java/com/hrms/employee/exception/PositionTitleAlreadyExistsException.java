package com.hrms.employee.exception;

public class PositionTitleAlreadyExistsException extends RuntimeException {

    public PositionTitleAlreadyExistsException(String title) {
        super("Position with title '" + title + "' already exists");
    }
}
