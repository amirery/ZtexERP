package com.example.app.modules.productcategory.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.productcategory.service.ProductCategoryService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/product-categories")
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    public ProductCategoryController(ProductCategoryService productCategoryService) {
        this.productCategoryService = productCategoryService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(
            @RequestParam(value = "categoryCode", required = false) String categoryCode,
            @RequestParam(value = "categoryName", required = false) String categoryName,
            @RequestParam(value = "level1", required = false) String level1,
            @RequestParam(value = "level2", required = false) String level2,
            @RequestParam(value = "level3", required = false) String level3) {
        return ApiResponse.ok(productCategoryService.list(categoryCode, categoryName, level1, level2, level3));
    }
}
