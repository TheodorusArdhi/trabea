package com.xacc.trabea.Role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    List<Role> findAllByOrderByIdAsc();

    Role findByName(String roleName);
}
