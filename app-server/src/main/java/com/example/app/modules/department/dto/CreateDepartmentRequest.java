package com.example.app.modules.department.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateDepartmentRequest extends DepartmentUpsertRequest {

    @Override
    @NotBlank(message = "部门编号 must not be blank")
    public String getDepartmentCode() {
        return super.getDepartmentCode();
    }

    @Override
    @NotBlank(message = "部门名称 must not be blank")
    public String getDepartmentName() {
        return super.getDepartmentName();
    }
}
