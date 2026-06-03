package com.hrms.employee.exception;

public class InvalidHireDateException extends RuntimeException {

    public InvalidHireDateException() {
        super("Дата прийому не може бути більше ніж на 30 днів у минулому");
    }

    public InvalidHireDateException(String message) {
        super(message);
    }
}
