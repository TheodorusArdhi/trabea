package com.xacc.trabea.PartTimeEmployee.dto;

import java.time.LocalDateTime;

public record PartTimeEmployeeResponseDto(
        Integer id,
        String fullName,
        String personalEmail,
        String workEmail,
        String personalPhoneNumber,
        LocalDateTime workSince
) {}