package com.example.app.modules.department.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.department.dto.CreateDepartmentRequest;
import com.example.app.modules.department.dto.DepartmentQueryRequest;
import com.example.app.modules.department.dto.DepartmentResponse;
import com.example.app.modules.department.dto.UpdateDepartmentRequest;
import com.example.app.modules.department.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public ApiResponse<PageResponse<DepartmentResponse>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "\u90e8\u95e8\u7f16\u53f7", required = false) String departmentCode,
            @RequestParam(value = "\u90e8\u95e8\u540d\u79f0", required = false) String departmentName) {
        DepartmentQueryRequest query = new DepartmentQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setDepartmentCode(departmentCode);
        query.setDepartmentName(departmentName);
        return ApiResponse.ok(departmentService.list(query));
    }

    @GetMapping("/{departmentCode}")
    public ApiResponse<DepartmentResponse> getByCode(@PathVariable("departmentCode") String departmentCode) {
        return ApiResponse.ok(departmentService.getByCode(departmentCode));
    }

    @PostMapping
    public ApiResponse<DepartmentResponse> create(@Valid @RequestBody CreateDepartmentRequest request) {
        return ApiResponse.ok(departmentService.create(request));
    }

    @PutMapping("/{departmentCode}")
    public ApiResponse<DepartmentResponse> update(@PathVariable("departmentCode") String oldDepartmentCode,
                                                  @Valid @RequestBody UpdateDepartmentRequest request) {
        return ApiResponse.ok(departmentService.update(oldDepartmentCode, request));
    }

    @DeleteMapping("/{departmentCode}")
    public ApiResponse<Void> delete(@PathVariable("departmentCode") String departmentCode) {
        departmentService.delete(departmentCode);
        return ApiResponse.okMessage("Department deleted");
    }
}
