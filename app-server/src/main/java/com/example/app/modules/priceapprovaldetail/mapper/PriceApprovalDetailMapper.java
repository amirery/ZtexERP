package com.example.app.modules.priceapprovaldetail.mapper;

import com.example.app.modules.priceapprovaldetail.dto.PriceApprovalDetailQueryRequest;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PriceApprovalDetailMapper {

    Map<String, Object> findById(@Param("id") Integer id);

    Map<String, Object> findByUuid(@Param("uuid") String uuid);

    long count(@Param("query") PriceApprovalDetailQueryRequest query);

    List<Map<String, Object>> findPage(@Param("query") PriceApprovalDetailQueryRequest query,
                                       @Param("offset") int offset,
                                       @Param("pageSize") int pageSize);

    List<Map<String, Object>> findList(@Param("query") PriceApprovalDetailQueryRequest query);

    int insert(@Param("entity") Map<String, Object> entity);

    int updateById(@Param("id") Integer id, @Param("entity") Map<String, Object> entity);

    int deleteById(@Param("id") Integer id);
}
