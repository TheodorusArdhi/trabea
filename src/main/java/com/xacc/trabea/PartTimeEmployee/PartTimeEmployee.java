package com.xacc.trabea.PartTimeEmployee;

import com.xacc.trabea.User.User;
import com.xacc.trabea.WorkSchedule.WorkSchedule;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "part_time_employees")
@Getter
@Setter
@NoArgsConstructor
public class PartTimeEmployee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 25)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "personal_email", nullable = false, unique = true, length = 100)
    private String personalEmail;

    @Column(name = "personal_phone_number", nullable = false, unique = true, length = 20)
    private String personalPhoneNumber;

    @Column(name = "last_education", nullable = false, length = 50)
    private String lastEducation;

    @Column(name = "on_going_education", length = 50)
    private String onGoingEducation;

    @Column(name = "join_date", nullable = false)
    private LocalDateTime joinDate = LocalDateTime.now();

    @Column(name = "resign_date")
    private LocalDateTime resignDate;

    // Relasi ManyToOne ke User via work_email
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_email", referencedColumnName = "work_email", nullable = false)
    private User user;

    // Relasi OneToMany ke WorkSchedule
    @OneToMany(mappedBy = "partTimeEmployee", cascade = CascadeType.ALL)
    private List<WorkSchedule> workSchedules = new ArrayList<>();
}