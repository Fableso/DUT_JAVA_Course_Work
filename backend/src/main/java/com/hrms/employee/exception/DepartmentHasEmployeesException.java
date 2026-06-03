package com.hrms.employee.exception;

public class DepartmentHasEmployeesException extends RuntimeException {

    public DepartmentHasEmployeesException(String departmentName) {
        super("Cannot delete department '" + departmentName + "' because it still has assigned employees");
    }
}
