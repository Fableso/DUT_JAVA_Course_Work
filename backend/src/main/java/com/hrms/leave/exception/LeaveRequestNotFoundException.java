package com.hrms.leave.exception;

import java.util.UUID;

public class LeaveRequestNotFoundException extends RuntimeException {
    public LeaveRequestNotFoundException(UUID id) {
        super("Leave request not found: " + id);
    }
}
