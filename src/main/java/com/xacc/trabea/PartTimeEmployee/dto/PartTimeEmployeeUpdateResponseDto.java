package com.xacc.trabea.PartTimeEmployee.dto;

public record PartTimeEmployeeUpdateResponseDto(
        Integer id,
        String firstName,
        String lastName,
        String personalEmail,
        String personalPhoneNumber,
        String lastEducation,
        String onGoingEducation
) {
}
