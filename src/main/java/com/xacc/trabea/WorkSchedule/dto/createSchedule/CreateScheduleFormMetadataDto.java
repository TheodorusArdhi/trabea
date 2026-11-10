package com.xacc.trabea.WorkSchedule.dto.createSchedule;

import java.time.LocalDate;
import java.util.List;

public record CreateScheduleFormMetadataDto(
        LocalDate startDate,
        LocalDate endDate,
        List<WorkShiftOptionDto> shifts
) {
    public record WorkShiftOptionDto(
            Integer id,
            String label
    ) {}
}