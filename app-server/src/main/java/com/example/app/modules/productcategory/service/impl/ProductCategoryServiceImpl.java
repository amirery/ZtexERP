package com.example.app.modules.productcategory.service.impl;

import com.example.app.modules.productcategory.mapper.ProductCategoryMapper;
import com.example.app.modules.productcategory.service.ProductCategoryService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private final ProductCategoryMapper productCategoryMapper;

    public ProductCategoryServiceImpl(ProductCategoryMapper productCategoryMapper) {
        this.productCategoryMapper = productCategoryMapper;
    }

    @Override
    public List<Map<String, Object>> list(String categoryCode,
                                          String categoryName,
                                          String level1,
                                          String level2,
                                          String level3) {
        return productCategoryMapper.findAll(categoryCode, categoryName, level1, level2, level3);
    }
}
