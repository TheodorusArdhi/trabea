package com.xacc.trabea.PartTimeEmployee;

import com.xacc.trabea.PartTimeEmployee.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/part-time-employee")
@RequiredArgsConstructor
public class PartTimeEmployeeController {

    private final PartTimeEmployeeService partTimeEmployeeService;

    @Tag(name = "Part-time Seluruh Pekerja")
    @Operation(summary = "access ADMINISTRATOR (Pengaturan Seluruh Pekerja)")
    @GetMapping
    public ResponseEntity<Page<PartTimeEmployeeResponseDto>> getAllPartTimeEmployees(
            @RequestParam(required = false, defaultValue = "0") int page,
            @RequestParam(required = false, defaultValue = "5") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<PartTimeEmployeeResponseDto> response = partTimeEmployeeService.getAllPartTimeEmployees(pageable);
        return ResponseEntity.ok(response);
    }

    @Tag(name = "Part-time Pendaftaran Edit")
    @Operation(summary = "access ADMINISTRATOR (Pendaftaran DAN Edit Pekerja Part-Time)")
    @GetMapping("/education-options")
    public ResponseEntity<List<DropdownOptionDto>> getEducationOptions() {
        return ResponseEntity.ok(partTimeEmployeeService.getEducationOptions());
    }

    @Tag(name = "Part-time Pendaftaran")
    @Operation(summary = "access ADMINISTRATOR (Pendaftaran Pekerja Part-Time)")
    @PostMapping("")
    public ResponseEntity<PartTimeEmployeeResponseDto> createPartTimeEmployee(
            @Valid @RequestBody PartTimeEmployeeCreateRequestDto requestDto) {
        PartTimeEmployeeResponseDto response = partTimeEmployeeService.createPartTimeEmployee(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Tag(name = "Part-time Edit")
    @Operation(summary = "access ADMINISTRATOR (Edit Pekerja)")
    @GetMapping("/{id}")
    public ResponseEntity<PartTimeEmployeeUpdateResponseDto> getPartTimeEmployeeById(
            @PathVariable Integer id) {
        PartTimeEmployeeUpdateResponseDto response = partTimeEmployeeService.getPartTimeEmployeeById(id);
        return ResponseEntity.ok(response);
    }

    @Tag(name = "Part-time Edit")
    @Operation(summary = "access ADMINISTRATOR (Edit Pekerja Part-Time)")
    @PutMapping("/{id}")
    public ResponseEntity<PartTimeEmployeeResponseDto> updatePartTimeEmployee(
            @PathVariable Integer id,
            @Valid @RequestBody PartTimeEmployeeUpdateRequestDto requestDto) {
        PartTimeEmployeeResponseDto response = partTimeEmployeeService.updatePartTimeEmployee(id, requestDto);
        return ResponseEntity.ok(response);
    }
}
