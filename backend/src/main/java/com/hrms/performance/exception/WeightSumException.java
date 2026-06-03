package com.hrms.performance.exception;

public class WeightSumException extends RuntimeException {
    public WeightSumException(int actual) {
        super("Metric weights would exceed 100%, current total: " + actual);
    }
}
