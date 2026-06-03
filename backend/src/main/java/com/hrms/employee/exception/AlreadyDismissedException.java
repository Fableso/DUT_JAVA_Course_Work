package com.hrms.employee.exception;

public class AlreadyDismissedException extends RuntimeException {
    public AlreadyDismissedException(Object id) {
        super("Співробітник з id=" + id + " вже звільнений");
    }
}
