package com.example.app.modules.companyname.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.companyname.service.CompanyNameService;

@RestController
@RequestMapping("/api/company-names")
public class CompanyNameController {

    private final CompanyNameService companyNameService;

    public CompanyNameController(CompanyNameService companyNameService) {
        this.companyNameService = companyNameService;
    }

@GetMapping
public ApiResponse<List<Map<String, Object>>> list(@RequestParam Map<String, Object> params) {
    System.out.println(params+"2222");
    return ApiResponse.ok(companyNameService.list(params));
}
}
