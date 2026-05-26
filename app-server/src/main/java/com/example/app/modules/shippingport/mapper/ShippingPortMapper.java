package com.example.app.modules.shippingport.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ShippingPortMapper {

    List<Map<String, Object>> findAll();
}
