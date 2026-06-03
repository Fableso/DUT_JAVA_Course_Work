package com.hrms.employee.service.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ChangeHistoryResponse {

    private UUID id;
    private String fieldName;
    private String oldValue;
    private String newValue;
    private String oldLabel;
    private String newLabel;
    private String changedByEmail;
    private LocalDateTime changedAt;
}
