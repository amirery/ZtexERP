package com.example.app.modules.foreignexchangerate.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.foreignexchangerate.service.ForeignExchangeRateService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/foreign-exchange-rates")
public class ForeignExchangeRateController {

    private final ForeignExchangeRateService foreignExchangeRateService;

    public ForeignExchangeRateController(ForeignExchangeRateService foreignExchangeRateService) {
        this.foreignExchangeRateService = foreignExchangeRateService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(foreignExchangeRateService.list());
    }
}
