package com.hrms.payroll.exception;

public class PayrollNotConfirmedException extends RuntimeException {

    public PayrollNotConfirmedException(int year, int month) {
        super("Payroll for %d/%02d is not confirmed yet — confirm before downloading PDF.".formatted(year, month));
    }
}
