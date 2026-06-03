package com.hrms.auth.exception;

public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException() {
        super("Невірний email або пароль");
    }
}
