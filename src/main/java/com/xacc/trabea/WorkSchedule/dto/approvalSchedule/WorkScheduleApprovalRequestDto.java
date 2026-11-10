package com.xacc.trabea.WorkSchedule.dto.approvalSchedule;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public record WorkScheduleApprovalRequestDto(
        @NotNull(message = "Status approval wajib diisi (true/false)")
        @JsonProperty("isApproved")
        Boolean isApproved

//        ,
//        @NotNull(message = "Manager ID wajib diisi")
//        @JsonProperty("managerId")
//        Integer managerId
) {}
