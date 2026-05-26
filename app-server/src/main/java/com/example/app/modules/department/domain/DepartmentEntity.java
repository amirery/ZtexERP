package com.example.app.modules.department.domain;

public class DepartmentEntity {

    private Integer id;
    private String departmentCode;
    private String departmentName;
    private String englishName;
    private String chineseAddress;
    private String englishAddress;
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
