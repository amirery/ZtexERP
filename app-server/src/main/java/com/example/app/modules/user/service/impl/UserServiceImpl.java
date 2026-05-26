package com.example.app.modules.user.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.department.dto.DepartmentQueryRequest;
import com.example.app.modules.department.dto.DepartmentResponse;
import com.example.app.modules.department.service.DepartmentService;
import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.dto.CreateUserRequest;
import com.example.app.modules.user.dto.UpdateUserRequest;
import com.example.app.modules.user.dto.UserMetadataResponse;
import com.example.app.modules.user.dto.UserOptionResponse;
import com.example.app.modules.user.dto.UserQueryRequest;
import com.example.app.modules.user.dto.UserResponse;
import com.example.app.modules.user.dto.UserUpsertRequest;
import com.example.app.modules.user.mapper.UserMapper;
import com.example.app.modules.user.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private static final List<UserOptionResponse> FACTORY_OPTIONS = List.of(
            option("绿岸", "绿岸"),
            option("诸暨", "诸暨")
    );

    private static final List<UserOptionResponse> GENDER_OPTIONS = List.of(
            option("男", "1"),
            option("女", "0")
    );

    private static final List<UserOptionResponse> DUTY_OPTIONS = List.of(
            option("总经理", "总经理"),
            option("财务主管", "财务主管"),
            option("出纳", "出纳"),
            option("管理员", "管理员")
    );

    private static final List<UserOptionResponse> ADMIN_OPTIONS = List.of(
            option("非管理员", "0"),
            option("管理员", "1")
    );

    private static final List<UserOptionResponse> USER_TYPE_OPTIONS = List.of(
            option("内部员工", "内部员工"),
            option("供应商", "供应商"),
            option("高级供应商", "高级供应商"),
            option("国外客户", "国外客户"),
            option("高级国外客户", "高级国外客户"),
            option("公司代理", "公司代理"),
            option("高级公司代理", "高级公司代理")
    );

    private static final List<UserOptionResponse> STATUS_OPTIONS = List.of(
            option("--", "--"),
            option("在职", "在职"),
            option("已离职", "已离职"),
            option("休假中", "休假中")
    );

    private static final Map<String, String> POSITION_MAP = createPositionMap();

    private final UserMapper userMapper;
    private final DepartmentService departmentService;

    public UserServiceImpl(UserMapper userMapper, DepartmentService departmentService) {
        this.userMapper = userMapper;
        this.departmentService = departmentService;
    }

    @Override
    public PageResponse<UserResponse> list(UserQueryRequest query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = userMapper.count(query);
        List<UserResponse> list = userMapper.findPage(query, offset, query.getPageSize()).stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public UserMetadataResponse getMetadata() {
        UserMetadataResponse response = new UserMetadataResponse();
        response.setDepartments(loadDepartmentOptions());
        response.setCompanies(toOptions(userMapper.findAllCompanies()));
        response.setFactories(FACTORY_OPTIONS);
        response.setGenders(GENDER_OPTIONS);
        response.setDuties(DUTY_OPTIONS);
        response.setAdminOptions(ADMIN_OPTIONS);
        response.setUserTypes(USER_TYPE_OPTIONS);
        response.setLeaders(toOptions(userMapper.findAllNames()));
        response.setStatuses(STATUS_OPTIONS);
        response.setPositions(POSITION_MAP.entrySet().stream()
                .map(entry -> option(entry.getValue(), entry.getKey()))
                .toList());
        return response;
    }

    @Override
    public UserResponse getByName(String name) {
        return toResponse(requireByName(name));
    }

    @Override
    public UserResponse create(CreateUserRequest request) {
        if (userMapper.findByName(request.getName()) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户姓名已存在: " + request.getName());
        }
        if (userMapper.findByCode(request.getCode()) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户编号已存在: " + request.getCode());
        }
        UserEntity entity = toEntity(request);
        if (entity.getAdmin() == null) {
            entity.setAdmin(Boolean.FALSE);
        }
        if (entity.getUpdatedTime() == null) {
            entity.setUpdatedTime(LocalDateTime.now());
        }
        userMapper.insert(entity);
        return getByName(entity.getName());
    }

    @Override
    public UserResponse update(String oldName, UpdateUserRequest request) {
        UserEntity existing = requireByName(oldName);
        String targetName = StringUtils.hasText(request.getName()) ? request.getName() : oldName;
        if (!Objects.equals(oldName, targetName) && userMapper.findByName(targetName) != null) {
            throw new BusinessException(HttpStatus.CONFLICT, "用户姓名已存在: " + targetName);
        }
        if (StringUtils.hasText(request.getCode())) {
            UserEntity sameCode = userMapper.findByCode(request.getCode());
            if (sameCode != null && !Objects.equals(sameCode.getName(), oldName)) {
                throw new BusinessException(HttpStatus.CONFLICT, "用户编号已存在: " + request.getCode());
            }
        }

        UserEntity entity = toEntity(request);
        entity.setName(targetName);
        mergeForUpdate(existing, entity);
        entity.setAdmin(existing.getAdmin());
        if (entity.getUpdatedTime() == null) {
            entity.setUpdatedTime(LocalDateTime.now());
        }
        userMapper.updateByName(oldName, entity);
        return getByName(targetName);
    }

    @Override
    public void delete(String name) {
        requireByName(name);
        userMapper.deleteByName(name);
    }

    private UserEntity requireByName(String name) {
        UserEntity entity = userMapper.findByName(name);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "用户不存在: " + name);
        }
        return entity;
    }

    private UserEntity toEntity(UserUpsertRequest request) {
        UserEntity entity = new UserEntity();
        entity.setCode(trimToNull(request.getCode()));
        entity.setName(trimToNull(request.getName()));
        entity.setEnglishName(trimToNull(request.getEnglishName()));
        entity.setGender(request.getGender());
        entity.setDepartmentCode(trimToNull(request.getDepartmentCode()));
        entity.setDepartmentName(trimToNull(request.getDepartmentName()));
        entity.setDepartmentEnglishName(trimToNull(request.getDepartmentEnglishName()));
        entity.setEmailAddress(trimToNull(request.getEmailAddress()));
        entity.setUserType(trimToNull(request.getUserType()));
        entity.setCustomerList(trimToNull(request.getCustomerList()));
        entity.setPosition(normalizePosition(request.getPosition()));
        entity.setDuty(trimToNull(request.getDuty()));
        entity.setAdmin(request.getAdmin());
        entity.setApprovalManager(trimToNull(request.getApprovalManager()));
        entity.setMenuPermission(trimToNull(request.getMenuPermission()));
        entity.setButtonPermission(trimToNull(request.getButtonPermission()));
        entity.setProductPermission(trimToNull(request.getProductPermission()));
        entity.setPassword(trimToNull(request.getPassword()));
        entity.setPasswordDate(request.getPasswordDate());
        entity.setPhone(trimToNull(request.getPhone()));
        entity.setFax(trimToNull(request.getFax()));
        entity.setEmail(trimToNull(request.getEmail()));
        entity.setUseUsers(trimToNull(request.getUseUsers()));
        entity.setSortNo(request.getSortNo());
        entity.setEditTargets(trimToNull(request.getEditTargets()));
        entity.setCompany(trimToNull(request.getCompany()));
        entity.setViewTargets(trimToNull(request.getViewTargets()));
        entity.setLeader(trimToNull(request.getLeader()));
        entity.setStatus(trimToNull(request.getStatus()));
        entity.setFactory(trimToNull(request.getFactory()));
        entity.setUpdatedTime(request.getUpdatedTime());
        return entity;
    }

    private void mergeForUpdate(UserEntity existing, UserEntity target) {
        if (target.getCode() == null) { target.setCode(existing.getCode()); }
        if (target.getEnglishName() == null) { target.setEnglishName(existing.getEnglishName()); }
        if (target.getGender() == null) { target.setGender(existing.getGender()); }
        if (target.getDepartmentCode() == null) { target.setDepartmentCode(existing.getDepartmentCode()); }
        if (target.getDepartmentName() == null) { target.setDepartmentName(existing.getDepartmentName()); }
        if (target.getDepartmentEnglishName() == null) { target.setDepartmentEnglishName(existing.getDepartmentEnglishName()); }
        if (target.getEmailAddress() == null) { target.setEmailAddress(existing.getEmailAddress()); }
        if (target.getUserType() == null) { target.setUserType(existing.getUserType()); }
        if (target.getCustomerList() == null) { target.setCustomerList(existing.getCustomerList()); }
        if (target.getPosition() == null) { target.setPosition(existing.getPosition()); }
        if (target.getDuty() == null) { target.setDuty(existing.getDuty()); }
        if (target.getAdmin() == null) { target.setAdmin(existing.getAdmin()); }
        if (target.getApprovalManager() == null) { target.setApprovalManager(existing.getApprovalManager()); }
        if (target.getMenuPermission() == null) { target.setMenuPermission(existing.getMenuPermission()); }
        if (target.getButtonPermission() == null) { target.setButtonPermission(existing.getButtonPermission()); }
        if (target.getProductPermission() == null) { target.setProductPermission(existing.getProductPermission()); }
        if (target.getPassword() == null) { target.setPassword(existing.getPassword()); }
        if (target.getPasswordDate() == null) { target.setPasswordDate(existing.getPasswordDate()); }
        if (target.getPhone() == null) { target.setPhone(existing.getPhone()); }
        if (target.getFax() == null) { target.setFax(existing.getFax()); }
        if (target.getEmail() == null) { target.setEmail(existing.getEmail()); }
        if (target.getUseUsers() == null) { target.setUseUsers(existing.getUseUsers()); }
        if (target.getSortNo() == null) { target.setSortNo(existing.getSortNo()); }
        if (target.getEditTargets() == null) { target.setEditTargets(existing.getEditTargets()); }
        if (target.getCompany() == null) { target.setCompany(existing.getCompany()); }
        if (target.getViewTargets() == null) { target.setViewTargets(existing.getViewTargets()); }
        if (target.getLeader() == null) { target.setLeader(existing.getLeader()); }
        if (target.getStatus() == null) { target.setStatus(existing.getStatus()); }
        if (target.getFactory() == null) { target.setFactory(existing.getFactory()); }
    }

    private UserResponse toResponse(UserEntity entity) {
        UserResponse response = new UserResponse();
        response.setCode(entity.getCode());
        response.setName(entity.getName());
        response.setEnglishName(entity.getEnglishName());
        response.setGender(entity.getGender());
        response.setDepartmentCode(entity.getDepartmentCode());
        response.setDepartmentName(entity.getDepartmentName());
        response.setDepartmentEnglishName(entity.getDepartmentEnglishName());
        response.setEmailAddress(entity.getEmailAddress());
        response.setUserType(entity.getUserType());
        response.setCustomerList(entity.getCustomerList());
        response.setPosition(entity.getPosition());
        response.setDuty(entity.getDuty());
        response.setAdmin(entity.getAdmin());
        response.setApprovalManager(entity.getApprovalManager());
        response.setMenuPermission(entity.getMenuPermission());
        response.setButtonPermission(entity.getButtonPermission());
        response.setProductPermission(entity.getProductPermission());
        response.setPassword(entity.getPassword());
        response.setPasswordDate(entity.getPasswordDate());
        response.setPhone(entity.getPhone());
        response.setFax(entity.getFax());
        response.setEmail(entity.getEmail());
        response.setUseUsers(entity.getUseUsers());
        response.setSortNo(entity.getSortNo());
        response.setEditTargets(entity.getEditTargets());
        response.setCompany(entity.getCompany());
        response.setViewTargets(entity.getViewTargets());
        response.setLeader(entity.getLeader());
        response.setStatus(entity.getStatus());
        response.setId(entity.getId());
        response.setFactory(entity.getFactory());
        response.setUpdatedTime(entity.getUpdatedTime());
        return response;
    }

    private List<UserOptionResponse> loadDepartmentOptions() {
        DepartmentQueryRequest query = new DepartmentQueryRequest();
        query.setPageNum(1);
        query.setPageSize(500);
        return departmentService.list(query).list().stream()
                .map(this::toDepartmentOption)
                .collect(Collectors.toList());
    }

    private UserOptionResponse toDepartmentOption(DepartmentResponse department) {
        String label = valueOrEmpty(department.getDepartmentName());
        String value = valueOrEmpty(department.getDepartmentCode());
        return option(label, value);
    }

    private List<UserOptionResponse> toOptions(List<String> values) {
        return values.stream()
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .map(item -> option(item, item))
                .toList();
    }

    private String normalizePosition(String value) {
        String trimmed = trimToNull(value);
        if (trimmed == null) {
            return null;
        }
        String[] parts = trimmed.split(",");
        List<String> normalized = new ArrayList<>();
        for (String part : parts) {
            String item = trimToNull(part);
            if (item == null) {
                continue;
            }
            if (POSITION_MAP.containsKey(item)) {
                normalized.add(item);
                continue;
            }
            String matched = POSITION_MAP.entrySet().stream()
                    .filter(entry -> entry.getValue().equals(item))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(item);
            normalized.add(matched);
        }
        return normalized.isEmpty() ? null : String.join(",", normalized.stream().distinct().toList());
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private static UserOptionResponse option(String label, String value) {
        return new UserOptionResponse(label, value);
    }

    private static Map<String, String> createPositionMap() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("A", "系统管理员");
        map.put("B", "总经理");
        map.put("C", "部门经理");
        map.put("D", "业务员");
        map.put("E", "单证员");
        map.put("F", "管理人员");
        map.put("G", "财务人员");
        map.put("H", "采购员");
        map.put("I", "跟单员");
        map.put("J", "仓库人员");
        map.put("K", "财务主管");
        return map;
    }
}
