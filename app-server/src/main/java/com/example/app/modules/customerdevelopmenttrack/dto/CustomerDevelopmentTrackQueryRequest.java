package com.example.app.modules.customerdevelopmenttrack.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class CustomerDevelopmentTrackQueryRequest {

    @Min(value = 1, message = "pageNum must be >= 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize must be >= 1")
    @Max(value = 200, message = "pageSize must be <= 200")
    private int pageSize = 10;

    @Size(max = 50, message = "customerId length must be <= 50")
    private String customerId;

    @Size(max = 50, message = "customerShortName length must be <= 50")
    private String customerShortName;

    @Size(max = 200, message = "customerName length must be <= 200")
    private String customerName;

    @Size(max = 50, message = "salesperson length must be <= 50")
    private String salesperson;

    @Size(max = 50, message = "customerStatus length must be <= 50")
    private String customerStatus;

    private Boolean completed;
    private Set<String> viewableOwnerNames;

    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerShortName() { return customerShortName; }
    public void setCustomerShortName(String customerShortName) { this.customerShortName = customerShortName; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getSalesperson() { return salesperson; }
    public void setSalesperson(String salesperson) { this.salesperson = salesperson; }
    public String getCustomerStatus() { return customerStatus; }
    public void setCustomerStatus(String customerStatus) { this.customerStatus = customerStatus; }
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public Set<String> getViewableOwnerNames() { return viewableOwnerNames; }
    public void setViewableOwnerNames(Set<String> viewableOwnerNames) { this.viewableOwnerNames = viewableOwnerNames; }
}
