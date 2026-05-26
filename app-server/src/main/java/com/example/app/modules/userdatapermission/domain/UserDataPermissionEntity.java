package com.example.app.modules.userdatapermission.domain;

public class UserDataPermissionEntity {

    private Integer id;
    private String name;
    private String masterTableName;
    private String masterTableAlias;
    private String editTargets;
    private String viewTargets;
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
