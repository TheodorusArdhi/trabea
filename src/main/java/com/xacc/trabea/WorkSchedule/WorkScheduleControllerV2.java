package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.WorkSchedule.dto.weeklySchedule.WeeklyScheduleGridResponseNewDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v2/work-schedule")
@RequiredArgsConstructor
public class WorkScheduleControllerV2 {

    private final WorkScheduleService workScheduleService;

    @GetMapping
    public ResponseEntity<WeeklyScheduleGridResponseNewDto> getWeeklyScheduleGrid(
            @RequestParam(defaultValue = "0") Integer weekOffset) {
        WeeklyScheduleGridResponseNewDto response = workScheduleService.getWeeklyScheduleGridNew(weekOffset);
        return ResponseEntity.ok(response);
    }
}
