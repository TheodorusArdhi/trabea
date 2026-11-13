package com.xacc.trabea.WorkSchedule.dto.weeklySchedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record WeeklyScheduleGridResponseNewDto(
        int weekOffset,
        LocalDate startDate,
        LocalDate endDate,
        List<ShiftRowDto> scheduleGrid
) {
    public record ShiftRowDto(
            Integer shiftId,
            String shiftName,
            String timeRange,
            // Key: Tanggal (Senin-Jumat), Value: List karyawan pada shift tersebut (kosong [] jika belum ada)
            Map<LocalDate, List<AssignedEmployeeDto>> dailyAssignments
    ) {}

    public record AssignedEmployeeDto(
            Integer id,
            String fullName
    ) {}
}