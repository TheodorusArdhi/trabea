package com.xacc.trabea.WorkSchedule.dto;

import java.time.LocalDate;

public record WorkScheduleResponseDto(
        Integer id,
        LocalDate workDate,
        Boolean isApproved,
        Integer partTimeEmployeeId,
        String partTimeEmployeeName,
        Integer workShiftId,
        String workShiftTimeRange
) {}