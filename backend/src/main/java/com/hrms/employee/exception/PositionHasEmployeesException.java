package com.hrms.employee.exception;

public class PositionHasEmployeesException extends RuntimeException {

    public PositionHasEmployeesException(String positionTitle) {
        super("Cannot delete position '" + positionTitle + "' because it still has assigned employees");
    }
}
