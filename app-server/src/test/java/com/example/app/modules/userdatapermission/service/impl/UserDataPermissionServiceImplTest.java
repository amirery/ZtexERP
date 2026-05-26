package com.example.app.modules.userdatapermission.service.impl;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.mapper.UserMapper;
import com.example.app.modules.userdatapermission.domain.UserDataPermissionEntity;
import com.example.app.modules.userdatapermission.mapper.UserDataPermissionMapper;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class UserDataPermissionServiceImplTest {

    private UserDataPermissionMapper userDataPermissionMapper;
    private UserMapper userMapper;
    private UserDataPermissionServiceImpl userDataPermissionService;

    @BeforeEach
    void setUp() {
        userDataPermissionMapper = Mockito.mock(UserDataPermissionMapper.class);
        userMapper = Mockito.mock(UserMapper.class);
        userDataPermissionService = new UserDataPermissionServiceImpl(userDataPermissionMapper, userMapper);
    }

    @Test
    void getViewableOwnersIncludesSelfAndParsedTargets() {
        when(userDataPermissionMapper.findByNameAndTableName("测试用户", "供应商调查表"))
                .thenReturn(permission("李四；王五,赵六，孙七、周八", null));

        Set<String> owners = userDataPermissionService.getViewableOwners("测试用户", "供应商调查表");

        assertTrue(owners.contains("测试用户"));
        assertTrue(owners.contains("李四"));
        assertTrue(owners.contains("王五"));
        assertTrue(owners.contains("赵六"));
        assertTrue(owners.contains("孙七"));
        assertTrue(owners.contains("周八"));
    }

    @Test
    void canViewAndEditAllowSelfWithoutPermissionRecord() {
        assertTrue(userDataPermissionService.canView("测试用户", "供应商调查表", "测试用户"));
        assertTrue(userDataPermissionService.canEdit("测试用户", "供应商调查表", "测试用户"));
    }

    @Test
    void canViewAndEditRespectConfiguredTargets() {
        when(userDataPermissionMapper.findByNameAndTableName("测试用户", "供应商调查表"))
                .thenReturn(permission("李四；王五", "赵六；孙七"));

        assertTrue(userDataPermissionService.canView("测试用户", "供应商调查表", "李四"));
        assertFalse(userDataPermissionService.canView("测试用户", "供应商调查表", "赵六"));
        assertTrue(userDataPermissionService.canEdit("测试用户", "供应商调查表", "赵六"));
        assertFalse(userDataPermissionService.canEdit("测试用户", "供应商调查表", "李四"));
    }

    @Test
    void systemAdminCanViewAllByPositionA() {
        when(userMapper.findByName("系统管理员")).thenReturn(user("系统管理员", "A", "D01"));

        Set<String> owners = userDataPermissionService.getViewableOwners("系统管理员", "供应商调查表");

        assertTrue(owners.contains("所有人员"));
        assertTrue(userDataPermissionService.canView("系统管理员", "供应商调查表", "任意人员"));
        assertFalse(userDataPermissionService.canEdit("系统管理员", "供应商调查表", "任意人员"));
    }

    @Test
    void departmentManagerCanViewSameDepartmentOnly() {
        when(userMapper.findByName("部门经理")).thenReturn(user("部门经理", "C", "D01"));
        when(userMapper.findByName("同部门员工")).thenReturn(user("同部门员工", "D", "D01"));
        when(userMapper.findByName("跨部门员工")).thenReturn(user("跨部门员工", "D", "D02"));
        when(userMapper.findNamesByDepartmentCode("D01")).thenReturn(List.of("部门经理", "同部门员工"));

        Set<String> owners = userDataPermissionService.getViewableOwners("部门经理", "供应商调查表");

        assertTrue(owners.contains("部门经理"));
        assertTrue(owners.contains("同部门员工"));
        assertTrue(userDataPermissionService.canView("部门经理", "供应商调查表", "同部门员工"));
        assertFalse(userDataPermissionService.canView("部门经理", "供应商调查表", "跨部门员工"));
    }

    private UserDataPermissionEntity permission(String viewTargets, String editTargets) {
        UserDataPermissionEntity entity = new UserDataPermissionEntity();
        entity.setViewTargets(viewTargets);
        entity.setEditTargets(editTargets);
        return entity;
    }

    private UserEntity user(String name, String position, String departmentCode) {
        UserEntity entity = new UserEntity();
        entity.setName(name);
        entity.setPosition(position);
        entity.setDepartmentCode(departmentCode);
        return entity;
    }
}
