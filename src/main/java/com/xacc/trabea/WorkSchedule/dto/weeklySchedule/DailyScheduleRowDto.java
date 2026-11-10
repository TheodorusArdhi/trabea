package com.xacc.trabea.WorkSchedule.dto.weeklySchedule;

import java.time.LocalDate;
import java.util.List;

public record DailyScheduleRowDto(
        LocalDate workDate,
        List<ShiftCellDto> shifts
) {}