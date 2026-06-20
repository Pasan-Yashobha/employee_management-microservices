package com.sba.employee_service.service;

import com.sba.employee_service.dto.ApiResponseDto;
import com.sba.employee_service.dto.EmployeeDto;

public interface EmployeeService {

    EmployeeDto saveEmployee(EmployeeDto employeeDto);

    ApiResponseDto getEmployeeById(Long id);
}
