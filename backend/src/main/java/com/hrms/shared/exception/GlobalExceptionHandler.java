package com.hrms.shared.exception;

import com.hrms.auth.exception.AccountLockedException;
import com.hrms.auth.exception.EmailAlreadyExistsException;
import com.hrms.auth.exception.InvalidCredentialsException;
import com.hrms.employee.exception.AlreadyDismissedException;
import com.hrms.employee.exception.DepartmentHasEmployeesException;
import com.hrms.employee.exception.DepartmentNameAlreadyExistsException;
import com.hrms.employee.exception.PositionHasEmployeesException;
import com.hrms.employee.exception.PositionTitleAlreadyExistsException;
import com.hrms.employee.exception.EmployeeEmailAlreadyExistsException;
import com.hrms.employee.exception.InvalidHireDateException;
import com.hrms.employee.exception.UnauthorizedEmployeeAccessException;
import com.hrms.leave.exception.InvalidLeaveDateException;
import com.hrms.leave.exception.LeaveOverlapException;
import com.hrms.payroll.exception.EmployeeNotActiveException;
import com.hrms.payroll.exception.PayrollAlreadyConfirmedException;
import com.hrms.payroll.exception.PayrollNotConfirmedException;
import com.hrms.leave.exception.LeaveRequestNotFoundException;
import com.hrms.leave.exception.LeaveStatusException;
import com.hrms.performance.exception.CycleAlreadyActiveException;
import com.hrms.performance.exception.CycleCompletedException;
import com.hrms.performance.exception.CycleNotFoundException;
import com.hrms.performance.exception.MetricNotFoundException;
import com.hrms.performance.exception.WeightSumException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ProblemDetail handleInvalidCredentials(InvalidCredentialsException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/invalid-credentials"));
        pd.setTitle("Invalid credentials");
        return pd;
    }

    @ExceptionHandler(AccountLockedException.class)
    public ProblemDetail handleAccountLocked(AccountLockedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.valueOf(423), ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/account-locked"));
        pd.setTitle("Account locked");
        pd.setProperty("lockedUntil", ex.getLockedUntil().toString());
        return pd;
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailExists(EmailAlreadyExistsException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/email-already-exists"));
        pd.setTitle("Email already exists");
        return pd;
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ProblemDetail handleNotFound(EntityNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/not-found"));
        pd.setTitle("Not found");
        return pd;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setType(URI.create("https://hrms.local/errors/validation"));
        pd.setTitle("Validation failed");
        pd.setDetail("Check the input data");

        List<String> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .toList();
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(EmployeeEmailAlreadyExistsException.class)
    public ProblemDetail handleEmployeeEmailExists(EmployeeEmailAlreadyExistsException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/employee-email-exists"));
        pd.setTitle("Employee email already exists");
        return pd;
    }

    @ExceptionHandler(InvalidHireDateException.class)
    public ProblemDetail handleInvalidHireDate(InvalidHireDateException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/invalid-hire-date"));
        pd.setTitle("Invalid hire date");
        return pd;
    }

    @ExceptionHandler(UnauthorizedEmployeeAccessException.class)
    public ProblemDetail handleUnauthorizedEmployeeAccess(UnauthorizedEmployeeAccessException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/unauthorized-employee-access"));
        pd.setTitle("Unauthorized employee access");
        return pd;
    }

    @ExceptionHandler(AlreadyDismissedException.class)
    public ProblemDetail handleAlreadyDismissed(AlreadyDismissedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/already-dismissed"));
        pd.setTitle("Employee already dismissed");
        return pd;
    }

    @ExceptionHandler(DepartmentNameAlreadyExistsException.class)
    public ProblemDetail handleDepartmentNameExists(DepartmentNameAlreadyExistsException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/department-name-exists"));
        pd.setTitle("Department name already exists");
        return pd;
    }

    @ExceptionHandler(DepartmentHasEmployeesException.class)
    public ProblemDetail handleDepartmentHasEmployees(DepartmentHasEmployeesException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/department-has-employees"));
        pd.setTitle("Department has employees");
        return pd;
    }

    @ExceptionHandler(PositionTitleAlreadyExistsException.class)
    public ProblemDetail handlePositionTitleExists(PositionTitleAlreadyExistsException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/position-title-exists"));
        pd.setTitle("Position title already exists");
        return pd;
    }

    @ExceptionHandler(PositionHasEmployeesException.class)
    public ProblemDetail handlePositionHasEmployees(PositionHasEmployeesException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/position-has-employees"));
        pd.setTitle("Position has employees");
        return pd;
    }

    @ExceptionHandler(EmployeeNotActiveException.class)
    public ProblemDetail handleEmployeeNotActive(EmployeeNotActiveException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/employee-not-active"));
        pd.setTitle("Employee is not active");
        return pd;
    }

    @ExceptionHandler(LeaveOverlapException.class)
    public ProblemDetail handleLeaveOverlap(LeaveOverlapException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/leave-overlap"));
        pd.setTitle("Leave overlap");
        return pd;
    }

    @ExceptionHandler(InvalidLeaveDateException.class)
    public ProblemDetail handleInvalidLeaveDate(InvalidLeaveDateException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/invalid-leave-date"));
        pd.setTitle("Invalid leave date");
        return pd;
    }

    @ExceptionHandler(PayrollAlreadyConfirmedException.class)
    public ProblemDetail handlePayrollConfirmed(PayrollAlreadyConfirmedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/payroll-already-confirmed"));
        pd.setTitle("Payroll already confirmed");
        return pd;
    }

    @ExceptionHandler(PayrollNotConfirmedException.class)
    public ProblemDetail handlePayrollNotConfirmed(PayrollNotConfirmedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/payroll-not-confirmed"));
        pd.setTitle("Payroll not confirmed");
        return pd;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Access denied");
        pd.setType(URI.create("https://hrms.local/errors/forbidden"));
        pd.setTitle("Forbidden");
        return pd;
    }

    @ExceptionHandler(CycleNotFoundException.class)
    public ProblemDetail handleCycleNotFound(CycleNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/cycle-not-found"));
        pd.setTitle("Cycle not found");
        return pd;
    }

    @ExceptionHandler(MetricNotFoundException.class)
    public ProblemDetail handleMetricNotFound(MetricNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/metric-not-found"));
        pd.setTitle("Metric not found");
        return pd;
    }

    @ExceptionHandler(CycleAlreadyActiveException.class)
    public ProblemDetail handleCycleAlreadyActive(CycleAlreadyActiveException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/cycle-already-active"));
        pd.setTitle("Cycle already active");
        return pd;
    }

    @ExceptionHandler(CycleCompletedException.class)
    public ProblemDetail handleCycleCompleted(CycleCompletedException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/cycle-completed"));
        pd.setTitle("Cycle completed");
        return pd;
    }

    @ExceptionHandler(WeightSumException.class)
    public ProblemDetail handleWeightSum(WeightSumException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setType(URI.create("https://hrms.local/errors/weight-sum-exceeded"));
        pd.setTitle("Weight sum exceeded");
        return pd;
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
        pd.setType(URI.create("https://hrms.local/errors/internal-server-error"));
        pd.setTitle("Internal server error");
        return pd;
    }
}
