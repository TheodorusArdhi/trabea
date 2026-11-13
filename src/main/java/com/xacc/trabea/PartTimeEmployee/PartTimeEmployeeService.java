package com.xacc.trabea.PartTimeEmployee;

import com.xacc.trabea.PartTimeEmployee.dto.*;
import com.xacc.trabea.Role.Role;
import com.xacc.trabea.Role.RoleRepository;
import com.xacc.trabea.User.User;
import com.xacc.trabea.User.UserRepository;
import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartTimeEmployeeService {

    private final PartTimeEmployeeRepository partTimeEmployeeRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PartTimeEmployeeMapper partTimeEmployeeMapper;
    private final PasswordEncoder passwordEncoder;
    @Value("${app.default.password}")
    private String password;

    @Transactional(readOnly = true)
    public Page<PartTimeEmployeeResponseDto> getAllPartTimeEmployees(Pageable pageable) {
        log.debug("Mengambil daftar pekerja part-time (page: {}, size: {})", pageable.getPageNumber(), pageable.getPageSize());

        Page<PartTimeEmployee> employeePage = partTimeEmployeeRepository.findAllEmployeesWithUser(pageable);

        return employeePage.map(emp -> {
            String fullName = emp.getFirstName() + " " + emp.getLastName();
            String workEmail = (emp.getUser() != null) ? emp.getUser().getWorkEmail() : null;

            return new PartTimeEmployeeResponseDto(
                    emp.getId(),
                    fullName,
                    emp.getPersonalEmail(),
                    workEmail,
                    emp.getPersonalPhoneNumber(),
                    emp.getJoinDate()
            );
        });
    }

    @Transactional(readOnly = true)
    public List<DropdownOptionDto> getEducationOptions() {
        List<DropdownOptionDto> list = Arrays.stream(EducationLevel.values())
                .map(level -> new DropdownOptionDto(level.name(), level.getLabel()))
                .toList();

        return list;
    }

    @Transactional
    public PartTimeEmployeeResponseDto createPartTimeEmployee(PartTimeEmployeeCreateRequestDto requestDto) {
        String workEmail = requestDto.firstName().toLowerCase().trim() + "." +
                requestDto.lastName().toLowerCase().trim() + "@trabea.co.id";
        log.debug("Mendaftarkan pekerja part-time baru dengan workEmail: {}", workEmail);

        var optionalUser = userRepository.findById(workEmail);

        if (optionalUser.isPresent()) {
            log.warn("Pendaftaran ditolak: Work email '{}' sudah terdaftar", workEmail);
            throw new RuntimeException("first name and last name already exists!");
        }

        Role rolePartTimer = roleRepository.findByName("PartTimer");

        User user = new User();
        user.setWorkEmail(workEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.addRole(rolePartTimer);
        User savedUser = userRepository.save(user);

        PartTimeEmployee partTimeEmployee = partTimeEmployeeMapper.toEntity(requestDto);
        partTimeEmployee.setUser(savedUser);
        partTimeEmployee.setJoinDate(LocalDateTime.now());
        PartTimeEmployee savedEmployee = partTimeEmployeeRepository.save(partTimeEmployee);

        log.info("Pekerja part-time baru berhasil dibuat: ID={}, Nama='{} {}', Email='{}'",
                savedEmployee.getId(), savedEmployee.getFirstName(), savedEmployee.getLastName(), workEmail);
        return partTimeEmployeeMapper.toDto(savedEmployee);
    }

    // [CACHE EVICT] Menghapus cache khusus ID karyawan yang diperbarui agar tidak terjadi stale data
    @CacheEvict(value = "employeeDetailCache", key = "#id")
    @Transactional
    public PartTimeEmployeeResponseDto updatePartTimeEmployee(Integer id, PartTimeEmployeeUpdateRequestDto requestDto) {
        // 1. Cari entitas PartTimeEmployee berdasarkan ID
        log.debug("Memperbarui data pekerja part-time ID: {}", id);
        PartTimeEmployee existingEmployee = partTimeEmployeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Update gagal: PartTimeEmployee ID {} tidak ditemukan", id);
                    return new RuntimeException("PartTimeEmployee dengan ID " + id + " tidak ditemukan");
                });

        // 2. Timpa nilai entitas lama dengan nilai baru dari DTO
        partTimeEmployeeMapper.updateEntityFromDto(requestDto, existingEmployee);

        // 3. Simpan perubahan ke database
        PartTimeEmployee updatedEmployee = partTimeEmployeeRepository.save(existingEmployee);

        log.info("Data pekerja part-time ID {} berhasil diperbarui", id);
        // 4. Kembalikan Response DTO
        return partTimeEmployeeMapper.toDto(updatedEmployee);
    }

    // [CACHEABLE] Menyimpan hasil ke RAM berdasarkan key ID karyawan
    @Cacheable(value = "employeeDetailCache", key = "#id")
    @Transactional(readOnly = true)
    public PartTimeEmployeeUpdateResponseDto getPartTimeEmployeeById(Integer id) {
        log.debug("Mengambil detail pekerja part-time ID: {}", id);

        PartTimeEmployee employee = partTimeEmployeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Karyawan paruh waktu dengan ID " + id + " tidak ditemukan"));

        String lastEdu = (employee.getLastEducation() != null) ? employee.getLastEducation() : null;
        String onGoingEdu = (employee.getOnGoingEducation() != null) ? employee.getOnGoingEducation() : null;

        return new PartTimeEmployeeUpdateResponseDto(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getPersonalEmail(),
                employee.getPersonalPhoneNumber(),
                lastEdu,
                onGoingEdu
        );
    }
}
