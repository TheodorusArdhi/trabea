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
import com.xacc.trabea.exception.ResourceNotFoundException;
import lombok.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkScheduleService {

    private final WorkScheduleRepository workScheduleRepository;
    private final WorkShiftRepository workShiftRepository;
    private final PartTimeEmployeeRepository partTimeEmployeeRepository;
    private final WorkScheduleMapper workScheduleMapper;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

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
                        .map(ws -> {
                            Integer id = ws.getPartTimeEmployee().getId();
                            String fullName = ws.getPartTimeEmployee().getFirstName() + " " + ws.getPartTimeEmployee().getLastName();
                            return new AssignedEmployeeDto(id,fullName);
                        })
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

    @Transactional(readOnly = true)
    public WeeklyScheduleGridResponseNewDto getWeeklyScheduleGridNew(int weekOffset) {
        // 1. Tentukan rentang tanggal Senin s/d Jumat berdasarkan weekOffset
        LocalDate monday = LocalDate.now()
                .plusWeeks(weekOffset)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate friday = monday.plusDays(4);

        List<LocalDate> weekDates = List.of(
                monday,
                monday.plusDays(1),
                monday.plusDays(2),
                monday.plusDays(3),
                friday
        );

        // 2. Tarik data master shift (Shift 1 - 4) dan jadwal yang sudah disetujui (isApproved = true)
        List<WorkShift> allShifts = workShiftRepository.findAll();
        List<WorkSchedule> approvedSchedules = workScheduleRepository.findApprovedSchedulesBetweenDates(monday, friday);

        // 3. OPTIMASI STREAM API: Pre-Grouping Satu Kali di Awal -> Kompleksitas O(N)
        Map<LocalDate, Map<Integer, List<WeeklyScheduleGridResponseNewDto.AssignedEmployeeDto>>> groupedScheduleMap = approvedSchedules.stream()
                .collect(Collectors.groupingBy(
                        WorkSchedule::getWorkDate,
                        Collectors.groupingBy(
                                ws -> ws.getWorkShift().getId(),
                                Collectors.mapping(
                                        ws -> new WeeklyScheduleGridResponseNewDto.AssignedEmployeeDto(
                                                ws.getPartTimeEmployee().getId(),
                                                ws.getPartTimeEmployee().getFirstName() + " " + ws.getPartTimeEmployee().getLastName()
                                        ),
                                        Collectors.toList()
                                )
                        )
                ));

        // 4. PENYUSUNAN MATRIKS (4 Shift x 5 Hari): Lookup Instan -> Kompleksitas O(1)
        List<WeeklyScheduleGridResponseNewDto.ShiftRowDto> scheduleGrid = new ArrayList<>();

        for (WorkShift shift : allShifts) {
            Map<LocalDate, List<WeeklyScheduleGridResponseNewDto.AssignedEmployeeDto>> dailyAssignments = new LinkedHashMap<>();

            for (LocalDate date : weekDates) {
                Map<Integer, List<WeeklyScheduleGridResponseNewDto.AssignedEmployeeDto>> shiftMapForDate =
                        groupedScheduleMap.getOrDefault(date, Collections.emptyMap());

                // Mengembalikan List<AssignedEmployeeDto> (atau empty list [] jika tidak ada yang mengambil shift)
                List<WeeklyScheduleGridResponseNewDto.AssignedEmployeeDto> assignedEmployees =
                        shiftMapForDate.getOrDefault(shift.getId(), Collections.emptyList());

                dailyAssignments.put(date, assignedEmployees);
            }

            String timeRange = shift.getStartTime().format(TIME_FORMATTER) + " - " + shift.getEndTime().format(TIME_FORMATTER);

            scheduleGrid.add(new WeeklyScheduleGridResponseNewDto.ShiftRowDto(
                    shift.getId(),
                    shift.getShiftName(),
                    timeRange,
                    dailyAssignments
            ));
        }

        log.debug("Berhasil menyusun matriks jadwal dengan AssignedEmployeeDto untuk periode {} s/d {}", monday, friday);

        return new WeeklyScheduleGridResponseNewDto(
                weekOffset,
                monday,
                friday,
                scheduleGrid
        );
    }

    @Transactional
    public WorkScheduleResponseDto createWorkSchedule(Integer employeeId, WorkScheduleCreateRequestDto requestDto) {
        log.debug("Pengajuan shift baru oleh employeeId: {} untuk tanggal: {}, shiftId: {}",
                employeeId, requestDto.workDate(), requestDto.workShiftId());

        LocalDate workDate = requestDto.workDate();

        // 1. Validasi Hari Kerja (Hanya Senin - Jumat)
        DayOfWeek dayOfWeek = workDate.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            log.warn("Pengajuan jadwal ditolak untuk employeeId {}: Pengajuan jadwal hanya diizinkan untuk hari kerja", employeeId);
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
            log.warn("Pengajuan jadwal ditolak untuk employeeId {}: batas maksimal 5 shift tercapai", employeeId);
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
        log.info("Jadwal kerja baru diajukan: scheduleId={}, employeeId={}, tanggal={}, shiftId={}",
                savedSchedule.getId(), employeeId, workDate, shift.getId());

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
        log.debug("Memproses approval jadwal ID: {} dengan status: {}", id, requestDto.isApproved());

        // 1. Fetch data WorkSchedule berdasarkan ID
        WorkSchedule workSchedule = workScheduleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Approval gagal: Jadwal kerja dengan ID {} tidak ditemukan", id);
                    return new ResourceNotFoundException("Jadwal kerja dengan ID " + id + " tidak ditemukan");
                });

        // 2. Fetch data Manager yang sedang login dari SecurityContext
        String currentWorkEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(currentWorkEmail)
                .orElseThrow(() -> {
                    log.warn("Approval gagal: Akun user '{}' tidak ditemukan", currentWorkEmail);
                    return new ResourceNotFoundException("User dengan email " + currentWorkEmail + " tidak ditemukan");
                });

        Employee manager = employeeRepository.findByUser(user)
                .orElseThrow(() -> {
                    log.warn("Approval gagal: Profil manager untuk user '{}' tidak ditemukan", currentWorkEmail);
                    return new ResourceNotFoundException("Profil manager tidak ditemukan");
                });

        // Validasi apakah schedule sudah pernah diproses sebelumnya
        if (workSchedule.getIsApproved() != null) {
            log.warn("Approval ditolak: Jadwal kerja ID {} sudah diproses sebelumnya", id);
            throw new IllegalArgumentException("Jadwal kerja dengan ID " + id + " sudah diproses manager");
        }

        // 3. Validasi Aturan Pemerataan Shift (Hanya berlaku saat Manager memilih Approve / true)
        if (Boolean.TRUE.equals(requestDto.isApproved())) {
            LocalDate workDate = workSchedule.getWorkDate();
            Integer targetShiftId = workSchedule.getWorkShift().getId();

            // Kueri 1: Hitung berapa karyawan yang sudah ter-approve pada target shift & tanggal ini[cite: 2]
            long approvedCountInTargetShift = workScheduleRepository
                    .countByWorkDateAndWorkShiftIdAndIsApprovedTrue(workDate, targetShiftId);

            // Jika target shift sudah diisi minimal 1 orang, pastikan seluruh shift lain pada hari itu sudah terisi
            if (approvedCountInTargetShift >= 1) {
                // Kueri 2: Langsung tarik entitas WorkShift yang kosong (tanpa perlu Kueri 3 findById)[cite: 2]
                List<WorkShift> uncoveredShifts = workScheduleRepository.findUncoveredShiftsByDate(workDate);

                if (!uncoveredShifts.isEmpty()) {
                    WorkShift emptyShift = uncoveredShifts.get(0);
                    String emptyShiftInfo = "Shift " + emptyShift.getId()
                            + " (" + emptyShift.getStartTime().format(TIME_FORMATTER)
                            + " - " + emptyShift.getEndTime().format(TIME_FORMATTER) + ")";

                    log.warn("Approval jadwal ID {} ditolak: {} pada tanggal {} masih kosong", id, emptyShiftInfo, workDate);

                    throw new IllegalArgumentException(
                            "Persetujuan ditolak: Shift " + targetShiftId
                                    + " pada tanggal " + workDate + " belum dapat ditambahkan karyawan ke-2 karena "
                                    + emptyShiftInfo + " masih kosong pada hari tersebut."
                    );
                }
            }
        }

        // 4. Update status persetujuan dan manager yang mengeksekusi
        workSchedule.setIsApproved(requestDto.isApproved());
        workSchedule.setManager(manager);

        // 5. Simpan perubahan ke database (Soft-flagging: data ditolak tetap tersimpan dengan isApproved = false)
        WorkSchedule updatedSchedule = workScheduleRepository.save(workSchedule);
        String statusLabel = Boolean.TRUE.equals(requestDto.isApproved()) ? "APPROVED" : "REJECTED";
        log.info("Jadwal kerja ID {} telah di-{} oleh manager '{}' (ID: {})",
                id, statusLabel, currentWorkEmail, manager.getId());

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