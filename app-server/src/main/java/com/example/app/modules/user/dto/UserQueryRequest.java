package com.example.app.modules.user.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class UserQueryRequest {

    @Min(value = 1, message = "pageNum 必须大于等于 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize 必须大于等于 1")
    @Max(value = 200, message = "pageSize 不能超过 200")
    private int pageSize = 10;

    @Size(max = 5, message = "编号长度不能超过 5")
    private String code;

    @Size(max = 20, message = "姓名长度不能超过 20")
    private String name;

    @Size(max = 20, message = "部门编号长度不能超过 20")
    private String departmentCode;

    @Size(max = 50, message = "部门名称长度不能超过 50")
    private String departmentName;

    @Size(max = 50, message = "状态长度不能超过 50")
    private String status;

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
