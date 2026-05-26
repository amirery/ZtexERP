package com.example.app.modules.customerdevelopmenttrack.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

public class CustomerDevelopmentTrackResponse {

    @JsonProperty("ID")
    private Integer id;
    @JsonProperty("客户ID")
    private String customerId;
    @JsonProperty("客户简称")
    private String customerShortName;
    @JsonProperty("客户名称")
    private String customerName;
    @JsonProperty("客户国家")
    private String customerCountry;
    @JsonProperty("日期")
    private LocalDateTime recordDate;
    @JsonProperty("客户地址")
    private String customerAddress;
    @JsonProperty("业务员")
    private String salesperson;
    @JsonProperty("客户来源")
    private String customerSource;
    @JsonProperty("客户联系人")
    private String customerContact;
    @JsonProperty("客户电话")
    private String customerPhone;
    @JsonProperty("邮箱微信")
    private String wechatOrEmail;
    @JsonProperty("客户销售规模")
    private String salesScale;
    @JsonProperty("客户销售平台")
    private String salesPlatform;
    @JsonProperty("客户状态")
    private String customerStatus;
    @JsonProperty("意向产品")
    private String intendedProduct;
    @JsonProperty("首次拜访时间")
    private String firstVisitTime;
    @JsonProperty("客户首次接触描述")
    private String firstContactDescription;
    @JsonProperty("报价情况")
    private String quotationStatus;
    @JsonProperty("样品情况")
    private String sampleStatus;
    @JsonProperty("二次回访记录")
    private String secondFollowUpRecord;
    @JsonProperty("二次回访时间")
    private String secondFollowUpTime;
    @JsonProperty("三次回访记录")
    private String thirdFollowUpRecord;
    @JsonProperty("三次回访时间")
    private String thirdFollowUpTime;
    @JsonProperty("成交难点")
    private String dealDifficulty;
    @JsonProperty("跟踪备注")
    private String trackingRemark;
    @JsonProperty("打印")
    private Boolean printed;
    @JsonProperty("提交")
    private Boolean submitted;
    @JsonProperty("签审状态")
    private String approvalStatus;
    @JsonProperty("部门名称")
    private String departmentName;
    @JsonProperty("业务员名称")
    private String salespersonName;
    @JsonProperty("完成")
    private Boolean completed;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerShortName() { return customerShortName; }
    public void setCustomerShortName(String customerShortName) { this.customerShortName = customerShortName; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerCountry() { return customerCountry; }
    public void setCustomerCountry(String customerCountry) { this.customerCountry = customerCountry; }
    public LocalDateTime getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDateTime recordDate) { this.recordDate = recordDate; }
    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }
    public String getSalesperson() { return salesperson; }
    public void setSalesperson(String salesperson) { this.salesperson = salesperson; }
    public String getCustomerSource() { return customerSource; }
    public void setCustomerSource(String customerSource) { this.customerSource = customerSource; }
    public String getCustomerContact() { return customerContact; }
    public void setCustomerContact(String customerContact) { this.customerContact = customerContact; }
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    public String getWechatOrEmail() { return wechatOrEmail; }
    public void setWechatOrEmail(String wechatOrEmail) { this.wechatOrEmail = wechatOrEmail; }
    public String getSalesScale() { return salesScale; }
    public void setSalesScale(String salesScale) { this.salesScale = salesScale; }
    public String getSalesPlatform() { return salesPlatform; }
    public void setSalesPlatform(String salesPlatform) { this.salesPlatform = salesPlatform; }
    public String getCustomerStatus() { return customerStatus; }
    public void setCustomerStatus(String customerStatus) { this.customerStatus = customerStatus; }
    public String getIntendedProduct() { return intendedProduct; }
    public void setIntendedProduct(String intendedProduct) { this.intendedProduct = intendedProduct; }
    public String getFirstVisitTime() { return firstVisitTime; }
    public void setFirstVisitTime(String firstVisitTime) { this.firstVisitTime = firstVisitTime; }
    public String getFirstContactDescription() { return firstContactDescription; }
    public void setFirstContactDescription(String firstContactDescription) { this.firstContactDescription = firstContactDescription; }
    public String getQuotationStatus() { return quotationStatus; }
    public void setQuotationStatus(String quotationStatus) { this.quotationStatus = quotationStatus; }
    public String getSampleStatus() { return sampleStatus; }
    public void setSampleStatus(String sampleStatus) { this.sampleStatus = sampleStatus; }
    public String getSecondFollowUpRecord() { return secondFollowUpRecord; }
    public void setSecondFollowUpRecord(String secondFollowUpRecord) { this.secondFollowUpRecord = secondFollowUpRecord; }
    public String getSecondFollowUpTime() { return secondFollowUpTime; }
    public void setSecondFollowUpTime(String secondFollowUpTime) { this.secondFollowUpTime = secondFollowUpTime; }
    public String getThirdFollowUpRecord() { return thirdFollowUpRecord; }
    public void setThirdFollowUpRecord(String thirdFollowUpRecord) { this.thirdFollowUpRecord = thirdFollowUpRecord; }
    public String getThirdFollowUpTime() { return thirdFollowUpTime; }
    public void setThirdFollowUpTime(String thirdFollowUpTime) { this.thirdFollowUpTime = thirdFollowUpTime; }
    public String getDealDifficulty() { return dealDifficulty; }
    public void setDealDifficulty(String dealDifficulty) { this.dealDifficulty = dealDifficulty; }
    public String getTrackingRemark() { return trackingRemark; }
    public void setTrackingRemark(String trackingRemark) { this.trackingRemark = trackingRemark; }
    public Boolean getPrinted() { return printed; }
    public void setPrinted(Boolean printed) { this.printed = printed; }
    public Boolean getSubmitted() { return submitted; }
    public void setSubmitted(Boolean submitted) { this.submitted = submitted; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getSalespersonName() { return salespersonName; }
    public void setSalespersonName(String salespersonName) { this.salespersonName = salespersonName; }
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
}
