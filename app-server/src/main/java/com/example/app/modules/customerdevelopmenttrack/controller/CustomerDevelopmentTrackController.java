package com.example.app.modules.customerdevelopmenttrack.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.customerdevelopmenttrack.dto.CreateCustomerDevelopmentTrackRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackQueryRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackResponse;
import com.example.app.modules.customerdevelopmenttrack.dto.UpdateCustomerDevelopmentTrackRequest;
import com.example.app.modules.customerdevelopmenttrack.service.CustomerDevelopmentTrackService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/customer-development-tracks")
public class CustomerDevelopmentTrackController {

    private final CustomerDevelopmentTrackService customerDevelopmentTrackService;

    public CustomerDevelopmentTrackController(CustomerDevelopmentTrackService customerDevelopmentTrackService) {
        this.customerDevelopmentTrackService = customerDevelopmentTrackService;
    }

    @GetMapping
    public ApiResponse<PageResponse<CustomerDevelopmentTrackResponse>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "customerId", required = false) String customerId,
            @RequestParam(value = "customerShortName", required = false) String customerShortName,
            @RequestParam(value = "customerName", required = false) String customerName,
            @RequestParam(value = "salesperson", required = false) String salesperson,
            @RequestParam(value = "customerStatus", required = false) String customerStatus,
            @RequestParam(value = "completed", required = false) Boolean completed) {
        CustomerDevelopmentTrackQueryRequest query = new CustomerDevelopmentTrackQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setCustomerId(customerId);
        query.setCustomerShortName(customerShortName);
        query.setCustomerName(customerName);
        query.setSalesperson(salesperson);
        query.setCustomerStatus(customerStatus);
        query.setCompleted(completed);
        return ApiResponse.ok(customerDevelopmentTrackService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<CustomerDevelopmentTrackResponse> getById(@PathVariable("id") Integer id) {
        return ApiResponse.ok(customerDevelopmentTrackService.getById(id));
    }

    @PostMapping
    public ApiResponse<CustomerDevelopmentTrackResponse> create(
            @Valid @RequestBody CreateCustomerDevelopmentTrackRequest request) {
        return ApiResponse.ok(customerDevelopmentTrackService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<CustomerDevelopmentTrackResponse> update(
            @PathVariable("id") Integer id,
            @Valid @RequestBody UpdateCustomerDevelopmentTrackRequest request) {
        return ApiResponse.ok(customerDevelopmentTrackService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        customerDevelopmentTrackService.delete(id);
        return ApiResponse.okMessage("客户开发跟踪记录已删除");
    }
}
