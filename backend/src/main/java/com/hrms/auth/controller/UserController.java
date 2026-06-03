package com.hrms.auth.controller;

import com.hrms.auth.domain.model.Role;
import com.hrms.auth.service.UserService;
import com.hrms.auth.service.dto.CreateUserRequest;
import com.hrms.auth.service.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Управління обліковими записами (тільки Admin)")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Створити новий обліковий запис")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Користувача створено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації"),
            @ApiResponse(responseCode = "409", description = "Email вже існує")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @Operation(summary = "Отримати список користувачів")
    @ApiResponse(responseCode = "200", description = "Список користувачів")
    @GetMapping
    public List<UserResponse> getUsers(
            @Parameter(description = "Фільтр за роллю") @RequestParam(required = false) Role role,
            @Parameter(description = "Фільтр за статусом") @RequestParam(required = false) Boolean active) {
        return userService.getAllUsers(role, active);
    }

    @Operation(summary = "Змінити роль користувача")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Роль оновлено"),
            @ApiResponse(responseCode = "404", description = "Користувача не знайдено")
    })
    @PatchMapping("/{id}/role")
    public UserResponse updateRole(
            @PathVariable UUID id,
            @RequestParam Role role) {
        return userService.updateRole(id, role);
    }

    @Operation(summary = "Деактивувати обліковий запис")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Акаунт деактивовано"),
            @ApiResponse(responseCode = "404", description = "Користувача не знайдено")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateUser(@PathVariable UUID id) {
        userService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Активувати обліковий запис")
    @ApiResponse(responseCode = "204", description = "Акаунт активовано")
    @PatchMapping("/{id}/activate")
    public ResponseEntity<Void> activateUser(@PathVariable UUID id) {
        userService.activateUser(id);
        return ResponseEntity.noContent().build();
    }
}
