package com.example.app.modules.department.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public class DepartmentUpsertRequest {

    @JsonProperty("部门编号")
    @Size(max = 5, message = "部门编号 length must be <= 5")
    private String departmentCode;

    @JsonProperty("部门名称")
    @Size(max = 60, message = "部门名称 length must be <= 60")
    private String departmentName;

    @JsonProperty("英文名称")
    @Size(max = 100, message = "英文名称 length must be <= 100")
    private String englishName;

    @JsonProperty("中文地址")
    @Size(max = 100, message = "中文地址 length must be <= 100")
    private String chineseAddress;

    @JsonProperty("英文地址")
    @Size(max = 100, message = "英文地址 length must be <= 100")
    private String englishAddress;

    @JsonProperty("部门经理")
    @Size(max = 30, message = "部门经理 length must be <= 30")
    private String manager;

    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    public String getChineseAddress() { return chineseAddress; }
    public void setChineseAddress(String chineseAddress) { this.chineseAddress = chineseAddress; }
    public String getEnglishAddress() { return englishAddress; }
    public void setEnglishAddress(String englishAddress) { this.englishAddress = englishAddress; }
    public String getManager() { return manager; }
    public void setManager(String manager) { this.manager = manager; }
}
