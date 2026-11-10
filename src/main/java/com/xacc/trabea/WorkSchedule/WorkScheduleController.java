package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.WorkSchedule.dto.*;
import com.xacc.trabea.WorkSchedule.dto.approvalSchedule.WorkScheduleApprovalRequestDto;
import com.xacc.trabea.WorkSchedule.dto.approvalSchedule.WorkSchedulePendingResponseDto;
import com.xacc.trabea.WorkSchedule.dto.createSchedule.CreateScheduleFormMetadataDto;
import com.xacc.trabea.WorkSchedule.dto.createSchedule.WorkScheduleCreateRequestDto;
import com.xacc.trabea.WorkSchedule.dto.weeklySchedule.WeeklyScheduleGridResponseDto;
import com.xacc.trabea.WorkSchedule.dto.weeklySchedule.detail.WorkScheduleDetailResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/work-schedule")
@RequiredArgsConstructor
public class WorkScheduleController {

    private final WorkScheduleService workScheduleService;

    @Tag(name = "Work Schedule Weekly Grid")
    @Operation(summary = "access MANAGER & PART TIMER (Jadwal)")
    @GetMapping
    public ResponseEntity<WeeklyScheduleGridResponseDto> getWeeklyScheduleGrid(
            @RequestParam(defaultValue = "0") Integer weekOffset) {
        WeeklyScheduleGridResponseDto response = workScheduleService.getWeeklyScheduleGrid(weekOffset);
        return ResponseEntity.ok(response);
    }

    @Tag(name = "Work Schedule Weekly Grid Detail")
    @Operation(summary = "access MANAGER (Jadwal Detail)")
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<WorkScheduleDetailResponseDto> getEmployeeProfileDetail(
            @PathVariable Integer employeeId) {
        WorkScheduleDetailResponseDto response = workScheduleService.getEmployeeProfileDetail(employeeId);
        return ResponseEntity.ok(response);
    }

    @Tag(name = "Work Schedule Create")
    @Operation(summary = "access PART TIMER (Permohonan shift)")
    @GetMapping("/booking-options")
    public ResponseEntity<CreateScheduleFormMetadataDto> getCreateScheduleFormMetadata() {
        return ResponseEntity.ok(workScheduleService.getCreateScheduleFormMetadata());
    }

    @Tag(name = "Work Schedule Create")
    @Operation(summary = "access PART TIMER (Permohonan shift)")
    @PostMapping("/{employeeId}")
    public ResponseEntity<WorkScheduleResponseDto> createWorkSchedule(
            @PathVariable Integer employeeId,
            @Valid @RequestBody WorkScheduleCreateRequestDto requestDto) {
        WorkScheduleResponseDto response = workScheduleService.createWorkSchedule(employeeId, requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Tag(name = "Work Schedule Approval")
    @Operation(summary = "access MANAGER (Approval Jadwal)")
    @GetMapping("/pending-approval")
    public ResponseEntity<Page<WorkSchedulePendingResponseDto>> getPendingWorkSchedules(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) Integer shiftId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<WorkSchedulePendingResponseDto> response = workScheduleService
                .getPendingWorkSchedules(fullName, shiftId, startDate, endDate, pageable);

        return ResponseEntity.ok(response);
    }

    @Tag(name = "Work Schedule Approval")
    @Operation(summary = "access MANAGER (Approval Jadwal)")
    @PatchMapping("/{id}/approval")
    public ResponseEntity<WorkScheduleResponseDto> approveOrRejectWorkSchedule(
            @PathVariable Integer id,
            @Valid @RequestBody WorkScheduleApprovalRequestDto requestDto) {
        WorkScheduleResponseDto response = workScheduleService.approveOrRejectWorkSchedule(id, requestDto);
        return ResponseEntity.ok(response);
    }
}