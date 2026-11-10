package com.xacc.trabea.WorkSchedule.dto.createSchedule;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record WorkScheduleCreateRequestDto(
        @NotNull(message = "Tanggal kerja wajib diisi")
        @JsonProperty("workDate")
        LocalDate workDate,

        @NotNull(message = "Shift ID wajib diisi")
        @JsonProperty("workShiftId")
        Integer workShiftId
) {}
