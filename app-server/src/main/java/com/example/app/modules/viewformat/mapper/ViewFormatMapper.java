package com.example.app.modules.viewformat.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ViewFormatMapper {

    List<Map<String, Object>> findByUserAndViewName(@Param("bindUser") String bindUser,
                                                    @Param("viewName") String viewName);

    int updateByPrimaryKey(@Param("entity") Map<String, Object> entity);

    int insert(@Param("entity") Map<String, Object> entity);

    int deleteUnsupportedFields(@Param("bindUser") String bindUser,
                                @Param("viewName") String viewName,
                                @Param("fldNames") List<String> fldNames);
}
