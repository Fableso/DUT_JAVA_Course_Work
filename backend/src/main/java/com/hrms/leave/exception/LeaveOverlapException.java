package com.hrms.leave.exception;

public class LeaveOverlapException extends RuntimeException {
    public LeaveOverlapException() {
        super("Leave request overlaps with an existing active request");
    }
}
