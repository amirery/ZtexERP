package com.example.app.modules.userdatapermission.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;

public class UserDataPermissionUpsertRequest {

    @JsonProperty("姓名")
    @Size(max = 20, message = "姓名 length must be <= 20")
    private String name;

    @JsonProperty("主表表名")
    @Size(max = 32, message = "主表表名 length must be <= 32")
    private String masterTableName;

    @JsonProperty("主表别名")
    @Size(max = 32, message = "主表别名 length must be <= 32")
    private String masterTableAlias;

    @JsonProperty("编辑对象")
    @Size(max = 1000, message = "编辑对象 length must be <= 1000")
    private String editTargets;

    @JsonProperty("查看对象")
    @Size(max = 1000, message = "查看对象 length must be <= 1000")
    private String viewTargets;

    @JsonProperty("允许审批")
    private Boolean allowApprove;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMasterTableName() { return masterTableName; }
    public void setMasterTableName(String masterTableName) { this.masterTableName = masterTableName; }
    public String getMasterTableAlias() { return masterTableAlias; }
    public void setMasterTableAlias(String masterTableAlias) { this.masterTableAlias = masterTableAlias; }
    public String getEditTargets() { return editTargets; }
    public void setEditTargets(String editTargets) { this.editTargets = editTargets; }
    public String getViewTargets() { return viewTargets; }
    public void setViewTargets(String viewTargets) { this.viewTargets = viewTargets; }
    public Boolean getAllowApprove() { return allowApprove; }
    public void setAllowApprove(Boolean allowApprove) { this.allowApprove = allowApprove; }
}
