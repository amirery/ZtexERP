package com.example.app.modules.shippingport.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.shippingport.service.ShippingPortService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipping-ports")
public class ShippingPortController {

    private final ShippingPortService shippingPortService;

    public ShippingPortController(ShippingPortService shippingPortService) {
        this.shippingPortService = shippingPortService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(shippingPortService.list());
    }
}
