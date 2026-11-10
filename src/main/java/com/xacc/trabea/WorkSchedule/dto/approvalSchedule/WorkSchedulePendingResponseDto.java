package com.xacc.trabea.WorkSchedule.dto.approvalSchedule;

import java.time.LocalDate;

public record WorkSchedulePendingResponseDto(
        Integer scheduleId,
        String fullName,
        LocalDate proposedDate,
        String shiftDescription,
        Boolean isApproved
) {}