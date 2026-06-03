package com.hrms.employee.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateContactsRequest {

    @NotBlank(message = "Телефон обов'язковий")
    @Pattern(regexp = "\\+380\\d{9}", message = "Введіть номер у форматі +380XXXXXXXXX")
    private String phone;

    @Size(max = 500)
    private String address;
}
