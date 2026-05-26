package com.example.app.modules.regioncountry.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.regioncountry.dto.RegionCountryResponse;
import com.example.app.modules.regioncountry.service.RegionCountryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/region-countries")
public class RegionCountryController {

    private final RegionCountryService regionCountryService;

    public RegionCountryController(RegionCountryService regionCountryService) {
        this.regionCountryService = regionCountryService;
    }

    @GetMapping
    public ApiResponse<List<RegionCountryResponse>> listCountries() {
        return ApiResponse.ok(regionCountryService.listCountries());
    }
}
