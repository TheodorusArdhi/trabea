package com.xacc.trabea.Employee;

import com.xacc.trabea.User.User;
import com.xacc.trabea.WorkSchedule.WorkSchedule;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 25)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    // Relasi ManyToOne ke User via work_email
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_email", referencedColumnName = "work_email", nullable = false)
    private User user;

    // Relasi OneToMany ke WorkSchedule sebagai Manager
    @OneToMany(mappedBy = "manager")
    private List<WorkSchedule> managedWorkSchedules = new ArrayList<>();
}