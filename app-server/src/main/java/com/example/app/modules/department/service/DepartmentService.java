package com.example.app.modules.department.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.department.dto.CreateDepartmentRequest;
import com.example.app.modules.department.dto.DepartmentQueryRequest;
import com.example.app.modules.department.dto.DepartmentResponse;
import com.example.app.modules.department.dto.UpdateDepartmentRequest;

public interface DepartmentService {

    PageResponse<DepartmentResponse> list(DepartmentQueryRequest query);

    DepartmentResponse getByCode(String departmentCode);

    DepartmentResponse create(CreateDepartmentRequest request);

    DepartmentResponse update(String oldDepartmentCode, UpdateDepartmentRequest request);

    void delete(String departmentCode);
}
