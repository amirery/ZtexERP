package com.example.app.modules.priceapprovaldetail.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.priceapprovaldetail.dto.PriceApprovalDetailQueryRequest;
import java.util.Map;

public interface PriceApprovalDetailService {

    PageResponse<Map<String, Object>> list(PriceApprovalDetailQueryRequest query);

    byte[] exportAll();

    Map<String, Object> getById(Integer id);

    Map<String, Object> create(Map<String, Object> request);

    Map<String, Object> update(Integer id, Map<String, Object> request);

    void delete(Integer id);
}
