package com.example.app.modules.companyname.mapper;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CompanyNameMapper {

    List<Map<String, Object>> findAll(Map<String, Object> params);
}
