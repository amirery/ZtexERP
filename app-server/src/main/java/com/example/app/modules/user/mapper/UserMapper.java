package com.example.app.modules.user.mapper;

import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.dto.UserQueryRequest;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    UserEntity findByName(@Param("name") String name);

    UserEntity findByCode(@Param("code") String code);

    long count(@Param("query") UserQueryRequest query);

    List<UserEntity> findPage(@Param("query") UserQueryRequest query, @Param("offset") int offset, @Param("pageSize") int pageSize);

    List<String> findAllNames();

    List<String> findAllCompanies();

    @Select("""
            SELECT [姓名]
            FROM [dbo].[用户表]
            WHERE [部门编号] = #{departmentCode}
              AND [姓名] IS NOT NULL
              AND LTRIM(RTRIM([姓名])) <> ''
            ORDER BY [姓名]
            """)
    List<String> findNamesByDepartmentCode(@Param("departmentCode") String departmentCode);

    int insert(UserEntity entity);

    int updateByName(@Param("oldName") String oldName, @Param("entity") UserEntity entity);

    int deleteByName(@Param("name") String name);
}
