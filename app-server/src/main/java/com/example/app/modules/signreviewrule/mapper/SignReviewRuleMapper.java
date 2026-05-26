package com.example.app.modules.signreviewrule.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SignReviewRuleMapper {

    List<Map<String, Object>> findAll();
}
