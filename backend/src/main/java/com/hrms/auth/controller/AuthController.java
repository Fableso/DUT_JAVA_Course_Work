package com.hrms.auth.controller;

import com.hrms.auth.security.UserPrincipal;
import com.hrms.auth.service.AuthService;
import com.hrms.auth.service.dto.ChangePasswordRequest;
import com.hrms.auth.service.dto.LoginRequest;
import com.hrms.auth.service.dto.LoginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Автентифікація та управління паролями")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Вхід до системи")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Успішний вхід, повертає JWT"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації"),
            @ApiResponse(responseCode = "401", description = "Невірні credentials"),
            @ApiResponse(responseCode = "423", description = "Акаунт заблоковано")
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @Operation(summary = "Зміна пароля", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пароль успішно змінено"),
            @ApiResponse(responseCode = "400", description = "Помилка валідації"),
            @ApiResponse(responseCode = "401", description = "Невірний поточний пароль")
    })
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        authService.changePassword(principal, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Вихід із системи (клієнтський)", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Виконано")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {

        return ResponseEntity.noContent().build();
    }
}
