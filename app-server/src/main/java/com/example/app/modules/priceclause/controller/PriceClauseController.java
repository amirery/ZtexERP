package com.example.app.modules.priceclause.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.priceclause.service.PriceClauseService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/price-clauses")
public class PriceClauseController {

    private final PriceClauseService priceClauseService;

    public PriceClauseController(PriceClauseService priceClauseService) {
        this.priceClauseService = priceClauseService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(priceClauseService.list());
    }
}
