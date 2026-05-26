package com.example.app.modules.priceclause.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PriceClauseMapper {

    List<Map<String, Object>> findAll();
}
