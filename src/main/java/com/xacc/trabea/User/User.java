package com.xacc.trabea.User;

import com.xacc.trabea.Employee.Employee;
import com.xacc.trabea.PartTimeEmployee.PartTimeEmployee;
import com.xacc.trabea.Role.Role;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @Column(name = "work_email", length = 100)
    private String workEmail;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    //INI SEBELUM @MANYTOMANY
    // Relasi OneToMany ke UserRole
//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<UserRole> userRoles = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "work_email"),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id")
    )
    private Set<Role> roles = new HashSet<>();

    // Relasi OneToMany ke Employee
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Employee> employees = new ArrayList<>();

    // Relasi OneToMany ke PartTimeEmployee
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<PartTimeEmployee> partTimeEmployees = new ArrayList<>();

    public void addRole(Role role){
        roles.add(role);
    }
}