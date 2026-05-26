package com.example.app.modules.viewformat.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.viewformat.dto.ViewFormatColumnRequest;
import com.example.app.modules.viewformat.service.ViewFormatService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/view-formats")
public class ViewFormatController {

    private final ViewFormatService viewFormatService;

    public ViewFormatController(ViewFormatService viewFormatService) {
        this.viewFormatService = viewFormatService;
    }

    @GetMapping("/columns")
    public ApiResponse<List<Map<String, Object>>> getColumns(@RequestParam("viewName") String viewName) {
        return ApiResponse.ok(viewFormatService.getColumns(viewName));
    }

    @PutMapping("/columns")
    public ApiResponse<List<Map<String, Object>>> saveColumns(
            @RequestParam("viewName") String viewName,
            @RequestBody List<ViewFormatColumnRequest> request) {
        return ApiResponse.ok(viewFormatService.saveColumns(viewName, request));
    }
}
