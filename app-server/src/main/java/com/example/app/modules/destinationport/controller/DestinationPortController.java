package com.example.app.modules.destinationport.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.destinationport.service.DestinationPortService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/destination-ports")
public class DestinationPortController {

    private final DestinationPortService destinationPortService;

    public DestinationPortController(DestinationPortService destinationPortService) {
        this.destinationPortService = destinationPortService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(destinationPortService.list());
    }
}
