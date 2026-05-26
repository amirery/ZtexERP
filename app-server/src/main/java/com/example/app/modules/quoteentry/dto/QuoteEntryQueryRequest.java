package com.example.app.modules.quoteentry.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class QuoteEntryQueryRequest {

    @Min(value = 1, message = "pageNum must be >= 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize must be >= 1")
    @Max(value = 200, message = "pageSize must be <= 200")
    private int pageSize = 10;

    @Size(max = 50, message = "departmentName length must be <= 50")
    private String departmentName;

    @Size(max = 50, message = "country length must be <= 50")
    private String country;

    @Size(max = 100, message = "customerShortName length must be <= 100")
    private String customerShortName;

    @Size(max = 200, message = "productCategory length must be <= 200")
    private String productCategory;

    @Size(max = 200, message = "productName length must be <= 200")
    private String productName;

    @Size(max = 30, message = "dateStart length must be <= 30")
    private String dateStart;

    @Size(max = 30, message = "dateEnd length must be <= 30")
    private String dateEnd;

    private Set<String> viewableOwnerNames;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCustomerShortName() {
        return customerShortName;
    }

    public void setCustomerShortName(String customerShortName) {
        this.customerShortName = customerShortName;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getDateStart() {
        return dateStart;
    }

    public void setDateStart(String dateStart) {
        this.dateStart = dateStart;
    }

    public String getDateEnd() {
        return dateEnd;
    }

    public void setDateEnd(String dateEnd) {
        this.dateEnd = dateEnd;
    }

    public Set<String> getViewableOwnerNames() {
        return viewableOwnerNames;
    }

    public void setViewableOwnerNames(Set<String> viewableOwnerNames) {
        this.viewableOwnerNames = viewableOwnerNames;
    }
}
