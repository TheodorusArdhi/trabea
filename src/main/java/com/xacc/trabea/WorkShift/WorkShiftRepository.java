package com.xacc.trabea.WorkShift;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkShiftRepository extends JpaRepository<WorkShift, Integer> {

    List<WorkShift> findAllByOrderByIdAsc();
}
