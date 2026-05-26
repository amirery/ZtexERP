package com.example.app.modules.customerdevelopmenttrack.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.customerdevelopmenttrack.dto.CreateCustomerDevelopmentTrackRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackQueryRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackResponse;
import com.example.app.modules.customerdevelopmenttrack.dto.UpdateCustomerDevelopmentTrackRequest;

public interface CustomerDevelopmentTrackService {

    PageResponse<CustomerDevelopmentTrackResponse> list(CustomerDevelopmentTrackQueryRequest query);

    CustomerDevelopmentTrackResponse getById(Integer id);

    CustomerDevelopmentTrackResponse create(CreateCustomerDevelopmentTrackRequest request);

    CustomerDevelopmentTrackResponse update(Integer id, UpdateCustomerDevelopmentTrackRequest request);

    void delete(Integer id);
}
