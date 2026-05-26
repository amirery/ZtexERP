package com.example.app.modules.viewformat.service;

import com.example.app.modules.viewformat.dto.ViewFormatColumnRequest;
import java.util.List;
import java.util.Map;

public interface ViewFormatService {

    List<Map<String, Object>> getColumns(String viewName);

    List<Map<String, Object>> saveColumns(String viewName, List<ViewFormatColumnRequest> columns);
}
