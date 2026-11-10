package com.xacc.trabea.WorkSchedule.dto.weeklySchedule;

import java.time.LocalDate;
import java.util.List;

public record WeeklyScheduleGridResponseDto(
        LocalDate startDate,
        LocalDate endDate,
        Integer currentWeekOffset,
        boolean hasPreviousWeek,
        boolean hasNextWeek,
        List<DailyScheduleRowDto> dailySchedules
) {}