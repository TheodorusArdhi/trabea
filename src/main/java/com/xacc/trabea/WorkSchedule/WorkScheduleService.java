package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.Employee.Employee;
import com.xacc.trabea.Employee.EmployeeRepository;
import com.xacc.trabea.PartTimeEmployee.PartTimeEmployee;
import com.xacc.trabea.PartTimeEmployee.PartTimeEmployeeRepository;
import com.xacc.trabea.User.User;
import com.xacc.trabea.User.UserRepository;
import com.xacc.trabea.WorkSchedule.dto.*;
import com.xacc.trabea.WorkSchedule.dto.approvalSchedule.WorkScheduleApprovalRequestDto;
import com.xacc.trabea.WorkSchedule.dto.approvalSchedule.WorkSchedulePendingResponseDto;
import com.xacc.trabea.WorkSchedule.dto.createSchedule.CreateScheduleFormMetadataDto;
import com.xacc.trabea.WorkSchedule.dto.createSchedule.WorkScheduleCreateRequestDto;
import com.xacc.trabea.WorkSchedule.dto.weeklySchedule.*;
import com.xacc.trabea.WorkSchedule.dto.weeklySchedule.detail.WorkScheduleDetailResponseDto;
import com.xacc.trabea.WorkShift.WorkShift;
import com.xacc.trabea.WorkShift.WorkShiftRepository;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final WorkShiftRepository workShiftRepository;
    private final PartTimeEmployeeRepository partTimeEmployeeRepository;
    private final WorkScheduleMapper workScheduleMapper;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public WeeklyScheduleGridResponseDto getWeeklyScheduleGrid(Integer weekOffset) {
        int offset = (weekOffset != null) ? weekOffset : 0;

        // 1. Hitung Senin & Jumat berdasarkan offset minggu
        LocalDate monday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .plusWeeks(offset);
        LocalDate friday = monday.plusDays(4);

        // 2. Ambil master shift
        List<WorkShift> masterShifts = workShiftRepository.findAllByOrderByIdAsc();

        // 3. Ambil data jadwal ter-approve
        List<WorkSchedule> approvedSchedules = workScheduleRepository
                .findApprovedSchedulesBetweenDates(monday, friday);

        // 4. Susun matriks harian
        List<DailyScheduleRowDto> dailySchedules = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            LocalDate currentDate = monday.plusDays(i);

            List<ShiftCellDto> shiftCells = new ArrayList<>();
            for (WorkShift shift : masterShifts) {
                List<AssignedEmployeeDto> assignedEmployees = approvedSchedules.stream()
                        .filter(ws -> ws.getWorkDate().equals(currentDate)
                                && ws.getWorkShift().getId().equals(shift.getId()))
                        .map(ws -> new AssignedEmployeeDto(
                                ws.getPartTimeEmployee().getId(),
                                ws.getPartTimeEmployee().getFirstName() + " " + ws.getPartTimeEmployee().getLastName()
                        ))
                        .toList();

                String timeRange = shift.getStartTime() + " - " + shift.getEndTime();
                shiftCells.add(new ShiftCellDto(
                        shift.getId(),
                        timeRange,
                        assignedEmployees
                ));
            }

            dailySchedules.add(new DailyScheduleRowDto(currentDate, shiftCells));
        }

        // 5. Metadata navigasi minggu
        boolean hasPreviousWeek = offset > 0;
        boolean hasNextWeek = offset < 1;

        return new WeeklyScheduleGridResponseDto(
                monday,
                friday,
                offset,
                hasPreviousWeek,
                hasNextWeek,
                dailySchedules
        );
    }

    @Transactional
    public WorkScheduleResponseDto createWorkSchedule(Integer employeeId, WorkScheduleCreateRequestDto requestDto) {
        LocalDate workDate = requestDto.workDate();

        // 1. Validasi Hari Kerja (Hanya Senin - Jumat)
        DayOfWeek dayOfWeek = workDate.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            throw new RuntimeException("Pengajuan jadwal hanya diizinkan untuk hari kerja (Senin - Jumat)");
        }

        // 2. Validasi Booking Window (Wajib minggu depan dari server time)
        LocalDate nextMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .plusWeeks(1);
        LocalDate nextFriday = nextMonday.plusDays(4);

        if (workDate.isBefore(nextMonday) || workDate.isAfter(nextFriday)) {
            throw new RuntimeException("Tanggal pengajuan harus berada pada periode minggu depan (" + nextMonday + " s/d " + nextFriday + ")");
        }

        // 3. Validasi Batas Maksimal Mingguan (Maks 5 Shift / 20 Jam)
        long totalWeeklyShifts = workScheduleRepository.countSchedulesByEmployeeAndDateRange(employeeId, nextMonday, nextFriday);
        if (totalWeeklyShifts >= 5) {
            throw new RuntimeException("Batas maksimal kerja 20 jam (5 shift) per minggu telah tercapai");
        }

        // 4. Validasi Shift Harian (Maks 2 Shift & Harus Berdampingan)
        List<Integer> existingShiftIds = workScheduleRepository.findShiftIdsByEmployeeIdAndWorkDate(employeeId, workDate);

        if (existingShiftIds.size() >= 2) {
            throw new RuntimeException("Maksimal pengambilan adalah 2 shift per hari");
        }

        if (existingShiftIds.size() == 1) {
            int existingShiftId = existingShiftIds.get(0);
            int requestedShiftId = requestDto.workShiftId();

            // Pengecekan selisih ID shift (harus bernilai 1 agar berdampingan)
            if (Math.abs(existingShiftId - requestedShiftId) != 1) {
                throw new RuntimeException("Pengambilan 2 shift dalam sehari harus bersebelahan (misal: Shift 1 & 2, Shift 2 & 3)");
            }
        }

        // 5. Fetch Entitas Karyawan & Master Shift
        PartTimeEmployee employee = partTimeEmployeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Karyawan paruh waktu dengan ID " + employeeId + " tidak ditemukan"));

        WorkShift shift = workShiftRepository.findById(requestDto.workShiftId())
                .orElseThrow(() -> new RuntimeException("Shift dengan ID " + requestDto.workShiftId() + " tidak ditemukan"));

        // 6. Simpan WorkSchedule Baru (Initial State: isApproved = null, manager = null)
        WorkSchedule workSchedule = new WorkSchedule();
        workSchedule.setPartTimeEmployee(employee);
        workSchedule.setWorkShift(shift);
        workSchedule.setWorkDate(workDate);
        workSchedule.setIsApproved(null);
        workSchedule.setManager(null);

        WorkSchedule savedSchedule = workScheduleRepository.save(workSchedule);

        return workScheduleMapper.toDto(savedSchedule);
    }

    @Transactional(readOnly = true)
    public WorkScheduleDetailResponseDto getEmployeeProfileDetail(Integer employeeId) {
        PartTimeEmployee employee = partTimeEmployeeRepository.findByIdWithUser(employeeId)
                .orElseThrow(() -> new RuntimeException("Karyawan paruh waktu dengan ID " + employeeId + " tidak ditemukan"));

        String fullName = employee.getFirstName() + " " + employee.getLastName();
        String workEmail = employee.getUser() != null ? employee.getUser().getWorkEmail() : null;

        return new WorkScheduleDetailResponseDto(
                fullName,
                workEmail,
                employee.getPersonalEmail(),
                employee.getPersonalPhoneNumber()
        );
    }

    @Transactional(readOnly = true)
    public CreateScheduleFormMetadataDto getCreateScheduleFormMetadata() {
        // Hitung Senin & Jumat minggu depan dari server time
        LocalDate nextMonday = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .plusWeeks(1);
        LocalDate nextFriday = nextMonday.plusDays(4);

        // Ambil daftar master shift dan rangkai label ringkas (ID & Jam Kerja)
        List<CreateScheduleFormMetadataDto.WorkShiftOptionDto> shiftOptions = workShiftRepository.findAllByOrderByIdAsc()
                .stream()
                .map(shift -> new CreateScheduleFormMetadataDto.WorkShiftOptionDto(
                        shift.getId(),
                        "Shift " + shift.getId() + " (" + shift.getStartTime() + " - " + shift.getEndTime() + ")"
                ))
                .toList();

        return new CreateScheduleFormMetadataDto(nextMonday, nextFriday, shiftOptions);
    }

    @Transactional
    public WorkScheduleResponseDto approveOrRejectWorkSchedule(Integer id, WorkScheduleApprovalRequestDto requestDto) {
        // 1. Fetch data WorkSchedule berdasarkan ID
        WorkSchedule workSchedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Jadwal kerja dengan ID " + id + " tidak ditemukan"));

        // 2. Fetch data Manager berdasarkan managerId
        String currentWorkEmail = SecurityContextHolder.getContext().getAuthentication().getName();

        User user = userRepository.findById(currentWorkEmail)
                .orElseThrow(() -> new RuntimeException("user tidak ditemukan"));

//        Employee manager = employeeRepository.findById(requestDto.managerId())
//                .orElseThrow(() -> new RuntimeException("Manager dengan ID " + requestDto.managerId() + " tidak ditemukan"));

        Employee manager = employeeRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("manager tidak ditemukan"));

        // validasi schedule sudah diproses atau belum
        if(workSchedule.getIsApproved() != null){
            throw new RuntimeException("Jadwal kerja dengan ID " + id + " sudah diproses manager");
        }

        // 3. Validasi Aturan Pemerataan Shift (Hanya berlaku saat Manager memilih Approve / true)
        if (Boolean.TRUE.equals(requestDto.isApproved())) {
            LocalDate workDate = workSchedule.getWorkDate();
            Integer targetShiftId = workSchedule.getWorkShift().getId();

            // Hitung berapa karyawan yang sudah ter-approve pada target shift & tanggal ini
            long approvedCountInTargetShift = workScheduleRepository
                    .countByWorkDateAndWorkShiftIdAndIsApprovedTrue(workDate, targetShiftId);

            // Jika target shift sudah diisi minimal 1 orang, pastikan seluruh shift lain pada hari itu sudah terisi
            if (approvedCountInTargetShift >= 1) {
                List<Integer> uncoveredShiftIds = workScheduleRepository.findUncoveredShiftIdsByDate(workDate);

                if (!uncoveredShiftIds.isEmpty()) {
                    // Ambil detail shift yang masih kosong untuk pesan kesalahan yang informatif
                    WorkShift emptyShift = workShiftRepository.findById(uncoveredShiftIds.get(0)).orElse(null);
                    String emptyShiftName = (emptyShift != null) ? "Shift ID " + emptyShift.getId().toString() : "Shift ID " + uncoveredShiftIds.get(0);

                    throw new RuntimeException("Persetujuan ditolak: Shift ID " + workSchedule.getWorkShift().getId()
                            + " pada tanggal " + workDate + " belum dapat ditambahkan karyawan ke-2 karena "
                            + emptyShiftName + " masih kosong pada hari tersebut.");
                }
            }
        }

        // 4. Update status persetujuan dan manager yang mengeksekusi
        workSchedule.setIsApproved(requestDto.isApproved());
        workSchedule.setManager(manager);

        // 5. Simpan perubahan ke database (Soft-flagging: data ditolak tetap tersimpan dengan isApproved = false)
        WorkSchedule updatedSchedule = workScheduleRepository.save(workSchedule);

        // 6. Kembalikan DTO balikan
        return workScheduleMapper.toDto(updatedSchedule);
    }

    @Transactional(readOnly = true)
    public Page<WorkSchedulePendingResponseDto> getPendingWorkSchedules(
            String fullName,
            Integer shiftId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        // Sanitasi parameter pencarian nama
        String cleanFullName = (fullName != null && !fullName.isBlank()) ? fullName.trim() : null;

        Page<WorkSchedule> pendingPage = workScheduleRepository.findPendingSchedulesWithFilter(
                cleanFullName, shiftId, startDate, endDate, pageable);

        return pendingPage.map(ws -> {
            String employeeFullName = ws.getPartTimeEmployee().getFirstName() + " " + ws.getPartTimeEmployee().getLastName();
            String shiftDescription = "Shift " + ws.getWorkShift().getId() + " ("
                    + ws.getWorkShift().getStartTime() + " - " + ws.getWorkShift().getEndTime() + ")";

            return new WorkSchedulePendingResponseDto(
                    ws.getId(),
                    employeeFullName,
                    ws.getWorkDate(),
                    shiftDescription,
                    ws.getIsApproved()
            );
        });
    }
}