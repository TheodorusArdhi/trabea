package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.WorkShift.WorkShift;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkScheduleRepository extends JpaRepository<WorkSchedule, Integer> {

    @Query("""
            SELECT ws FROM WorkSchedule ws
            JOIN FETCH ws.partTimeEmployee p
            JOIN FETCH ws.workShift s
            WHERE ws.workDate BETWEEN :startDate AND :endDate
              AND ws.isApproved = true
            ORDER BY ws.workDate ASC, s.id ASC
            """)
    List<WorkSchedule> findApprovedSchedulesBetweenDates(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
    SELECT CASE WHEN COUNT(ws) > 0 THEN true ELSE false END
    FROM WorkSchedule ws
    WHERE ws.partTimeEmployee.id = :employeeId
      AND ws.workDate = :workDate
      AND ws.workShift.id = :shiftId
    """)
    boolean existsSchedule(
            @Param("employeeId") Integer employeeId,
            @Param("workDate") LocalDate workDate,
            @Param("shiftId") Integer shiftId
    );

    @Query("""
            SELECT ws FROM WorkSchedule ws
            JOIN FETCH ws.partTimeEmployee p
            JOIN FETCH p.user u
            WHERE ws.id = :id AND ws.isApproved = true
            """)
    Optional<WorkSchedule> findApprovedByIdWithDetails(@Param("id") Integer id);

    @Query(value = """
            SELECT ws FROM WorkSchedule ws
            JOIN FETCH ws.partTimeEmployee p
            JOIN FETCH ws.workShift s
            WHERE ws.isApproved IS NULL
              AND (:fullName IS NULL OR LOWER(CONCAT(p.firstName, ' ', p.lastName)) LIKE LOWER(CONCAT('%', CAST(:fullName AS string), '%')))
              AND (:shiftId IS NULL OR s.id = :shiftId)
              AND (:startDate IS NULL OR ws.workDate >= :startDate)
              AND (:endDate IS NULL OR ws.workDate <= :endDate)
            """,
            countQuery = """
            SELECT COUNT(ws) FROM WorkSchedule ws
            JOIN ws.partTimeEmployee p
            JOIN ws.workShift s
            WHERE ws.isApproved IS NULL
              AND (:fullName IS NULL OR LOWER(CONCAT(p.firstName, ' ', p.lastName)) LIKE LOWER(CONCAT('%', CAST(:fullName AS string), '%')))
              AND (:shiftId IS NULL OR s.id = :shiftId)
              AND (:startDate IS NULL OR ws.workDate >= :startDate)
              AND (:endDate IS NULL OR ws.workDate <= :endDate)
            """)
    Page<WorkSchedule> findPendingSchedulesWithFilter(
            @Param("fullName") String fullName,
            @Param("shiftId") Integer shiftId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable
    );

    //Ambil daftar ID shift yang sudah terdaftar milik karyawan pada tanggal tertentu
    @Query("""
            SELECT ws.workShift.id FROM WorkSchedule ws
            WHERE ws.partTimeEmployee.id = :employeeId
              AND ws.workDate = :workDate
            """)
    List<Integer> findShiftIdsByEmployeeIdAndWorkDate(
            @Param("employeeId") Integer employeeId,
            @Param("workDate") LocalDate workDate
    );

    //Hitung total pengajuan shift karyawan pada rentang tanggal tertentu (mingguan)
    @Query("""
            SELECT COUNT(ws) FROM WorkSchedule ws
            WHERE ws.partTimeEmployee.id = :employeeId
              AND ws.workDate BETWEEN :startDate AND :endDate
            """)
    long countSchedulesByEmployeeAndDateRange(
            @Param("employeeId") Integer employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    //Hitung jumlah karyawan yang sudah disetujui (isApproved = true) pada tanggal dan shift spesifik
    @Query("""
        SELECT COUNT(ws) FROM WorkSchedule ws
        WHERE ws.workDate = :workDate
          AND ws.workShift.id = :workShiftId
          AND ws.isApproved = true
        """)
    long countByWorkDateAndWorkShiftIdAndIsApprovedTrue(
            @Param("workDate") LocalDate workDate,
            @Param("workShiftId") Integer workShiftId
    );

    //Cari ID master shift yang belum memiliki karyawan ter-approve sama sekali pada tanggal tersebut
    @Query("""
            SELECT s FROM WorkShift s
            WHERE s.id NOT IN (
                SELECT ws.workShift.id FROM WorkSchedule ws
                WHERE ws.workDate = :workDate AND ws.isApproved = true
            )
            ORDER BY s.id ASC
            """)
    List<WorkShift> findUncoveredShiftsByDate(@Param("workDate") LocalDate workDate);
}
