package com.example.app.modules.foreignexchangerate.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ForeignExchangeRateMapper {

    List<Map<String, Object>> findAll();
}
