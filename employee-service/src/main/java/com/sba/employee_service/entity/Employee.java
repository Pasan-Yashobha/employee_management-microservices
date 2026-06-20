package com.sba.employee_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employee")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long customerIid;

    private String firstName;
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    private String departmentCode;
    private String organizationCode;
}
