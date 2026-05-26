package com.example.app.modules.department.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DepartmentResponse {

    @JsonProperty("ID")
    private Integer id;

    @JsonProperty("部门编号")
    private String departmentCode;

    @JsonProperty("部门名称")
    private String departmentName;

    @JsonProperty("英文名称")
    private String englishName;

    @JsonProperty("中文地址")
    private String chineseAddress;

    @JsonProperty("英文地址")
    private String englishAddress;

    @JsonProperty("部门经理")
    private String manager;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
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
