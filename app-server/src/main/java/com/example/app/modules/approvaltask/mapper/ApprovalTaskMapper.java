package com.example.app.modules.approvaltask.mapper;

import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ApprovalTaskMapper {

    Map<String, Object> findByDocument(@Param("documentName") String documentName,
                                       @Param("documentNo") String documentNo);

    int insert(@Param("entity") Map<String, Object> entity);

    int updateByTaskId(@Param("taskId") String taskId, @Param("entity") Map<String, Object> entity);
}
