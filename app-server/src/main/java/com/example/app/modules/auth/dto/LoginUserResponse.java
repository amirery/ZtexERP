package com.example.app.modules.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginUserResponse {

    @JsonProperty("编号")
    private String code;

    @JsonProperty("姓名")
    private String name;

    @JsonProperty("部门编号")
    private String departmentCode;

    @JsonProperty("部门名称")
    private String departmentName;

    @JsonProperty("状态")
    private String status;

    @JsonProperty("菜单权限")
    private String menuPermission;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMenuPermission() {
        return menuPermission;
    }

    public void setMenuPermission(String menuPermission) {
        this.menuPermission = menuPermission;
    }
}
