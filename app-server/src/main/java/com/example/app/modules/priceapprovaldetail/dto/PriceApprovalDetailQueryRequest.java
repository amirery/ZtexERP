package com.example.app.modules.priceapprovaldetail.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class PriceApprovalDetailQueryRequest {

    @Min(value = 1, message = "pageNum must be >= 1")
    private int pageNum = 1;

    @Min(value = 1, message = "pageSize must be >= 1")
    @Max(value = 200, message = "pageSize must be <= 200")
    private int pageSize = 10;

    @Size(max = 30, message = "priceBatch length must be <= 30")
    private String priceBatch;

    @Size(max = 50, message = "customerShortName length must be <= 50")
    private String customerShortName;

    @Size(max = 40, message = "productNo length must be <= 40")
    private String productNo;

    @Size(max = 50, message = "creatorName length must be <= 50")
    private String creatorName;

    @Size(max = 30, message = "approvalStatus length must be <= 30")
    private String approvalStatus;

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

    public String getPriceBatch() {
        return priceBatch;
    }

    public void setPriceBatch(String priceBatch) {
        this.priceBatch = priceBatch;
    }

    public String getCustomerShortName() {
        return customerShortName;
    }

    public void setCustomerShortName(String customerShortName) {
        this.customerShortName = customerShortName;
    }

    public String getProductNo() {
        return productNo;
    }

    public void setProductNo(String productNo) {
        this.productNo = productNo;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public void setCreatorName(String creatorName) {
        this.creatorName = creatorName;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public Set<String> getViewableOwnerNames() {
        return viewableOwnerNames;
    }

    public void setViewableOwnerNames(Set<String> viewableOwnerNames) {
        this.viewableOwnerNames = viewableOwnerNames;
    }
}
