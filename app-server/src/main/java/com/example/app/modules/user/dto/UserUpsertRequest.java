package com.example.app.modules.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class UserUpsertRequest {

    @JsonProperty("编号")
    @Size(max = 5, message = "编号长度不能超过 5")
    private String code;

    @JsonProperty("姓名")
    @Size(max = 20, message = "姓名长度不能超过 20")
    private String name;

    @JsonProperty("英文名")
    @Size(max = 60, message = "英文名长度不能超过 60")
    private String englishName;

    @JsonProperty("性别")
    private Boolean gender;

    @JsonProperty("部门编号")
    @Size(max = 5, message = "部门编号长度不能超过 5")
    private String departmentCode;

    @JsonProperty("部门名称")
    @Size(max = 50, message = "部门名称长度不能超过 50")
    private String departmentName;

    @JsonProperty("部门英文名")
    @Size(max = 50, message = "部门英文名长度不能超过 50")
    private String departmentEnglishName;

    @JsonProperty("邮箱地址")
    @Size(max = 50, message = "邮箱地址长度不能超过 50")
    private String emailAddress;

    @JsonProperty("人员类型")
    @Size(max = 50, message = "人员类型长度不能超过 50")
    private String userType;

    @JsonProperty("客户列表")
    private String customerList;

    @JsonProperty("岗位")
    @Size(max = 20, message = "岗位长度不能超过 20")
    private String position;

    @JsonProperty("职务")
    @Size(max = 30, message = "职务长度不能超过 30")
    private String duty;

    @JsonProperty("管理员")
    private Boolean admin;

    @JsonProperty("审批经理")
    @Size(max = 30, message = "审批经理长度不能超过 30")
    private String approvalManager;

    @JsonProperty("菜单权限")
    private String menuPermission;

    @JsonProperty("按钮权限")
    @Size(max = 50, message = "按钮权限长度不能超过 50")
    private String buttonPermission;

    @JsonProperty("产品属性权限")
    private String productPermission;

    @JsonProperty("密码")
    @Size(max = 50, message = "密码长度不能超过 50")
    private String password;

    @JsonProperty("密码日期")
    private LocalDateTime passwordDate;

    @JsonProperty("电话")
    @Size(max = 50, message = "电话长度不能超过 50")
    private String phone;

    @JsonProperty("传真")
    @Size(max = 50, message = "传真长度不能超过 50")
    private String fax;

    @JsonProperty("EMAIL")
    @Size(max = 50, message = "EMAIL 长度不能超过 50")
    private String email;

    @JsonProperty("使用人员")
    private String useUsers;

    @JsonProperty("序号")
    private Integer sortNo;

    @JsonProperty("编辑对象")
    private String editTargets;

    @JsonProperty("所属公司")
    @Size(max = 50, message = "所属公司长度不能超过 50")
    private String company;

    @JsonProperty("查看对象")
    private String viewTargets;

    @JsonProperty("上级领导")
    @Size(max = 50, message = "上级领导长度不能超过 50")
    private String leader;

    @JsonProperty("状态")
    @Size(max = 50, message = "状态长度不能超过 50")
    private String status;

    @JsonProperty("所属工厂")
    @Size(max = 50, message = "所属工厂长度不能超过 50")
    private String factory;

    @JsonProperty("更新时间")
    private LocalDateTime updatedTime;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    public Boolean getGender() { return gender; }
    public void setGender(Boolean gender) { this.gender = gender; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getDepartmentEnglishName() { return departmentEnglishName; }
    public void setDepartmentEnglishName(String departmentEnglishName) { this.departmentEnglishName = departmentEnglishName; }
    public String getEmailAddress() { return emailAddress; }
    public void setEmailAddress(String emailAddress) { this.emailAddress = emailAddress; }
    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
    public String getCustomerList() { return customerList; }
    public void setCustomerList(String customerList) { this.customerList = customerList; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getDuty() { return duty; }
    public void setDuty(String duty) { this.duty = duty; }
    public Boolean getAdmin() { return admin; }
    public void setAdmin(Boolean admin) { this.admin = admin; }
    public String getApprovalManager() { return approvalManager; }
    public void setApprovalManager(String approvalManager) { this.approvalManager = approvalManager; }
    public String getMenuPermission() { return menuPermission; }
    public void setMenuPermission(String menuPermission) { this.menuPermission = menuPermission; }
    public String getButtonPermission() { return buttonPermission; }
    public void setButtonPermission(String buttonPermission) { this.buttonPermission = buttonPermission; }
    public String getProductPermission() { return productPermission; }
    public void setProductPermission(String productPermission) { this.productPermission = productPermission; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public LocalDateTime getPasswordDate() { return passwordDate; }
    public void setPasswordDate(LocalDateTime passwordDate) { this.passwordDate = passwordDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getFax() { return fax; }
    public void setFax(String fax) { this.fax = fax; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUseUsers() { return useUsers; }
    public void setUseUsers(String useUsers) { this.useUsers = useUsers; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public String getEditTargets() { return editTargets; }
    public void setEditTargets(String editTargets) { this.editTargets = editTargets; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getViewTargets() { return viewTargets; }
    public void setViewTargets(String viewTargets) { this.viewTargets = viewTargets; }
    public String getLeader() { return leader; }
    public void setLeader(String leader) { this.leader = leader; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getFactory() { return factory; }
    public void setFactory(String factory) { this.factory = factory; }
    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }
}
