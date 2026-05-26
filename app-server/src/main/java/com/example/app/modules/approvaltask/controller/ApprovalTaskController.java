package com.example.app.modules.approvaltask.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.approvaltask.service.ApprovalTaskService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/approval-tasks")
public class ApprovalTaskController {

    private final ApprovalTaskService approvalTaskService;

    public ApprovalTaskController(ApprovalTaskService approvalTaskService) {
        this.approvalTaskService = approvalTaskService;
    }

    @GetMapping("/search")
    public ApiResponse<Map<String, Object>> findByDocument(@RequestParam("单据名称") String documentName,
                                                           @RequestParam("单据号码") String documentNo) {
        return ApiResponse.ok(approvalTaskService.findByDocument(documentName, documentNo));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok(approvalTaskService.create(request));
    }

    @PutMapping("/{taskId}")
    public ApiResponse<Map<String, Object>> update(@PathVariable("taskId") String taskId,
                                                   @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(approvalTaskService.update(taskId, request));
    }
}
