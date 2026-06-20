package com.sba.department_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class DepartmentDto {

    private Long departmentId;
    private String departmentName;
    private String departmentDescription;
    private String departmentCode;
}
