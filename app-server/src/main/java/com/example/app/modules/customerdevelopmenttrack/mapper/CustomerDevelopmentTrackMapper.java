package com.example.app.modules.customerdevelopmenttrack.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.app.modules.customerdevelopmenttrack.domain.CustomerDevelopmentTrackEntity;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackQueryRequest;

@Mapper
public interface CustomerDevelopmentTrackMapper {

    CustomerDevelopmentTrackEntity findById(@Param("id") Integer id);

    CustomerDevelopmentTrackEntity findByCustomerId(@Param("customerId") String customerId);

    long count(@Param("query") CustomerDevelopmentTrackQueryRequest query);

    List<CustomerDevelopmentTrackEntity> findPage(@Param("query") CustomerDevelopmentTrackQueryRequest query,
                                                  @Param("offset") int offset,
                                                  @Param("pageSize") int pageSize);

    int insert(CustomerDevelopmentTrackEntity entity);

    int updateById(@Param("id") Integer id, @Param("entity") CustomerDevelopmentTrackEntity entity);

    int deleteById(@Param("id") Integer id);
}
