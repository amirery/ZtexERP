package com.example.app.modules.quoteentry.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.quoteentry.dto.QuoteEntryQueryRequest;
import java.util.Map;

public interface QuoteEntryService {

    PageResponse<Map<String, Object>> list(QuoteEntryQueryRequest query);

    byte[] export(QuoteEntryQueryRequest query);

    Map<String, Object> getById(Integer id);

    Map<String, Object> create(Map<String, Object> request);

    Map<String, Object> update(Integer id, Map<String, Object> request);

    void delete(Integer id);
}
