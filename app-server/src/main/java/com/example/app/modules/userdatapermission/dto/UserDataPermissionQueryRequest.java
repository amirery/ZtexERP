package com.example.app.modules.userdatapermission.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class UserDataPermissionQueryRequest {

    @Min(value = 1, message = "pageNum must be >= 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize must be >= 1")
    @Max(value = 200, message = "pageSize must be <= 200")
    private int pageSize = 10;

    @Size(max = 20, message = "姓名 length must be <= 20")
    private String name;

    @Size(max = 32, message = "主表表名 length must be <= 32")
    private String masterTableName;

    @Size(max = 32, message = "主表别名 length must be <= 32")
    private String masterTableAlias;

    private Boolean allowApprove;

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMasterTableName() { return masterTableName; }
    public void setMasterTableName(String masterTableName) { this.masterTableName = masterTableName; }
    public String getMasterTableAlias() { return masterTableAlias; }
    public void setMasterTableAlias(String masterTableAlias) { this.masterTableAlias = masterTableAlias; }
    public Boolean getAllowApprove() { return allowApprove; }
    public void setAllowApprove(Boolean allowApprove) { this.allowApprove = allowApprove; }
}
