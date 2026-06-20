package com.sba.department_service.controller;

import com.sba.department_service.dto.DepartmentDto;
import com.sba.department_service.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PostMapping("/save")
    public ResponseEntity<DepartmentDto> saveDepartment(@RequestBody DepartmentDto departmentDto) {
        DepartmentDto saveDepartmentDto = departmentService.saveDepartment(departmentDto);
        return new ResponseEntity<>(saveDepartmentDto, HttpStatus.OK);
    }

    @GetMapping(
            path = "/get-department-by-id",
            params = "department-id"
    )
    public ResponseEntity<DepartmentDto> getDepartmentById(@RequestParam("department-id") Long departmentId) {
        DepartmentDto departmentDto = departmentService.getDepartmentById(departmentId);
        return new ResponseEntity<>(departmentDto, HttpStatus.CREATED);
    }

    @GetMapping(path = "/get-department-by-code/{department-code}")
    public ResponseEntity<DepartmentDto> getDepartmentByCode(@PathVariable(value = "department-code") String departmentCode) {
        DepartmentDto departmentDto = departmentService.getDepartmentByCode(departmentCode);
        return new ResponseEntity<>(departmentDto, HttpStatus.OK);
    }
}
