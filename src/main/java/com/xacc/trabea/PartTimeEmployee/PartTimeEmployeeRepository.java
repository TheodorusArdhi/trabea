package com.xacc.trabea.PartTimeEmployee;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PartTimeEmployeeRepository extends JpaRepository<PartTimeEmployee, Integer> {

    @Query("""
    SELECT p FROM PartTimeEmployee p JOIN FETCH p.user
    """)
    List<PartTimeEmployee> findAllWithUser();

    @Query("""
            SELECT p FROM PartTimeEmployee p
            LEFT JOIN FETCH p.user u
            WHERE p.id = :employeeId
            """)
    Optional<PartTimeEmployee> findByIdWithUser(@Param("employeeId") Integer employeeId);

    @Query(value = """
            SELECT p FROM PartTimeEmployee p
            LEFT JOIN FETCH p.user u
            """,
            countQuery = "SELECT COUNT(p) FROM PartTimeEmployee p")
    Page<PartTimeEmployee> findAllEmployeesWithUser(Pageable pageable);
}

