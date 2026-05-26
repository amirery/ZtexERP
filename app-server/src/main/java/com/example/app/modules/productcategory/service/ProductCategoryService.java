package com.example.app.modules.productcategory.service;

import java.util.List;
import java.util.Map;

public interface ProductCategoryService {

    List<Map<String, Object>> list(String categoryCode,
                                   String categoryName,
                                   String level1,
                                   String level2,
                                   String level3);
}
