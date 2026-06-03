package com.hrms.payroll.exception;

public class PayrollAlreadyConfirmedException extends RuntimeException {

    public PayrollAlreadyConfirmedException(int year, int month) {
        super("Payroll for %d-%02d is already confirmed and cannot be recalculated".formatted(year, month));
    }
}
