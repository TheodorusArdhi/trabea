package com.xacc.trabea.WorkShift;

import com.xacc.trabea.WorkSchedule.WorkSchedule;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_shifts")
@Getter
@Setter
@NoArgsConstructor
public class WorkShift {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    // Relasi OneToMany ke WorkSchedule
    @OneToMany(mappedBy = "workShift", cascade = CascadeType.ALL)
    private List<WorkSchedule> workSchedules = new ArrayList<>();

    public String getidToString() {
        return String.valueOf(id);
    }

    public String getShiftName() { return String.valueOf(id);
    }
}
