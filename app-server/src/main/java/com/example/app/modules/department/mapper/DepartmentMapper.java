package com.example.app.modules.department.mapper;

import com.example.app.modules.department.domain.DepartmentEntity;
import com.example.app.modules.department.dto.DepartmentQueryRequest;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DepartmentMapper {

    DepartmentEntity findByCode(@Param("departmentCode") String departmentCode);

    DepartmentEntity findByName(@Param("departmentName") String departmentName);

    long count(@Param("query") DepartmentQueryRequest query);

    List<DepartmentEntity> findPage(@Param("query") DepartmentQueryRequest query,
                                    @Param("offset") int offset,
                                    @Param("pageSize") int pageSize);

    int insert(DepartmentEntity entity);

    int updateByCode(@Param("oldDepartmentCode") String oldDepartmentCode, @Param("entity") DepartmentEntity entity);

    int deleteByCode(@Param("departmentCode") String departmentCode);
}
