package com.example.app.modules.messagecenter.mapper;

import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MessageCenterMapper {

    Map<String, Object> findById(@Param("id") Integer id);

    int insert(@Param("entity") Map<String, Object> entity);

    int updateById(@Param("id") Integer id, @Param("entity") Map<String, Object> entity);
}
