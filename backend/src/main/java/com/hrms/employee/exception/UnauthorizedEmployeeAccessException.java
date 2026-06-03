package com.hrms.employee.exception;

public class UnauthorizedEmployeeAccessException extends RuntimeException {

    public UnauthorizedEmployeeAccessException() {
        super("Ви не маєте доступу до редагування цього профілю");
    }
}
