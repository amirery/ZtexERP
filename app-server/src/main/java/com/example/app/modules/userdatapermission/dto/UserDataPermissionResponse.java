package com.example.app.modules.userdatapermission.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class UserDataPermissionResponse {

    @JsonProperty("ID")
    private Integer id;

    @JsonProperty("姓名")
    private String name;

    @JsonProperty("主表表名")
    private String masterTableName;

    @JsonProperty("主表别名")
    private String masterTableAlias;

    @JsonProperty("编辑对象")
    private String editTargets;

    @JsonProperty("查看对象")
    private String viewTargets;

    @JsonProperty("允许审批")
    private Boolean allowApprove;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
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
