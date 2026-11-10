package com.xacc.trabea.WorkSchedule;

import com.xacc.trabea.Employee.Employee;
import com.xacc.trabea.PartTimeEmployee.PartTimeEmployee;
import com.xacc.trabea.WorkShift.WorkShift;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "work_schedules")
@Getter
@Setter
@NoArgsConstructor
public class WorkSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "is_approved")
    private Boolean isApproved;

    // Relasi ManyToOne ke Employee (ManagerId - Nullable)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    // Relasi ManyToOne ke PartTimeEmployee (PartTimeEmployeeId - Not Null)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "part_time_employee_id", nullable = false)
    private PartTimeEmployee partTimeEmployee;

    // Relasi ManyToOne ke WorkShift (WorkShiftId - Not Null)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_shift_id", nullable = false)
    private WorkShift workShift;
}
