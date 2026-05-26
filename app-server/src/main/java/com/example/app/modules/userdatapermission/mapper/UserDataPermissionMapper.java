package com.example.app.modules.userdatapermission.mapper;

import com.example.app.modules.userdatapermission.domain.UserDataPermissionEntity;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionQueryRequest;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserDataPermissionMapper {

    UserDataPermissionEntity findById(@Param("id") Integer id);

    UserDataPermissionEntity findByNameAndTableName(@Param("name") String name,
                                                    @Param("masterTableName") String masterTableName);

    long count(@Param("query") UserDataPermissionQueryRequest query);

    List<UserDataPermissionEntity> findPage(@Param("query") UserDataPermissionQueryRequest query,
                                            @Param("offset") int offset,
                                            @Param("pageSize") int pageSize);

    int insert(UserDataPermissionEntity entity);

    int updateById(@Param("id") Integer id, @Param("entity") UserDataPermissionEntity entity);

    int deleteById(@Param("id") Integer id);
}
