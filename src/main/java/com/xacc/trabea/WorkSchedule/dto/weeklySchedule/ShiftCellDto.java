package com.xacc.trabea.WorkSchedule.dto.weeklySchedule;

import java.util.List;

public record ShiftCellDto(
        Integer shiftId,
        String timeRange,
        List<AssignedEmployeeDto> assignedEmployees
) {}