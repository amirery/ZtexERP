package com.example.app.modules.system.controller;

import com.example.app.common.web.ApiResponse;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/system")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("application", "app-server");
        payload.put("status", "UP");
        payload.put("timestamp", OffsetDateTime.now().toString());
        return ApiResponse.ok(payload);
    }
}
