package com.example.app.modules.productcategory.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProductCategoryMapper {

    List<Map<String, Object>> findAll(@Param("categoryCode") String categoryCode,
                                      @Param("categoryName") String categoryName,
                                      @Param("level1") String level1,
                                      @Param("level2") String level2,
                                      @Param("level3") String level3);
}
