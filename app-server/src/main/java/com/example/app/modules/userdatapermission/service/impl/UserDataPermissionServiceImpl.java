package com.example.app.modules.userdatapermission.service.impl;

import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.mapper.UserMapper;
import com.example.app.modules.userdatapermission.domain.UserDataPermissionEntity;
import com.example.app.modules.userdatapermission.dto.CreateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UpdateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionQueryRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionResponse;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionUpsertRequest;
import com.example.app.modules.userdatapermission.mapper.UserDataPermissionMapper;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserDataPermissionServiceImpl implements UserDataPermissionService {

    private static final Set<String> ALL_USERS_TOKENS = Set.of(
            UserDataPermissionService.ALL_USERS_TOKEN,
            "全部人员",
            "所有人",
            "全部人",
            "*"
    );
    private static final String POSITION_SYSTEM_ADMIN = "A";
    private static final String POSITION_GENERAL_MANAGER = "B";
    private static final String POSITION_DEPARTMENT_MANAGER = "C";

    private final UserDataPermissionMapper userDataPermissionMapper;
    private final UserMapper userMapper;

    public UserDataPermissionServiceImpl(UserDataPermissionMapper userDataPermissionMapper, UserMapper userMapper) {
        this.userDataPermissionMapper = userDataPermissionMapper;
        this.userMapper = userMapper;
    }

    @Override
    public PageResponse<UserDataPermissionResponse> list(UserDataPermissionQueryRequest query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = userDataPermissionMapper.count(query);
        List<UserDataPermissionResponse> list = userDataPermissionMapper.findPage(query, offset, query.getPageSize()).stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public UserDataPermissionResponse getById(Integer id) {
        return toResponse(requireById(id));
    }

    @Override
    public UserDataPermissionResponse create(CreateUserDataPermissionRequest request) {
        ensureUnique(request.getName(), request.getMasterTableName(), null);
        UserDataPermissionEntity entity = toEntity(request);
        userDataPermissionMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public UserDataPermissionResponse update(Integer id, UpdateUserDataPermissionRequest request) {
        UserDataPermissionEntity existing = requireById(id);
        UserDataPermissionEntity entity = toEntity(request);

        String targetName = StringUtils.hasText(request.getName()) ? request.getName() : existing.getName();
        String targetMasterTableName = StringUtils.hasText(request.getMasterTableName())
                ? request.getMasterTableName()
                : existing.getMasterTableName();

        ensureUnique(targetName, targetMasterTableName, id);

        entity.setName(targetName);
        entity.setMasterTableName(targetMasterTableName);
        mergeForUpdate(existing, entity);
        userDataPermissionMapper.updateById(id, entity);
        return getById(id);
    }

    @Override
    public void delete(Integer id) {
        requireById(id);
        userDataPermissionMapper.deleteById(id);
    }

    @Override
    public Set<String> getViewableOwners(String currentUserName, String masterTableName) {
        String normalizedCurrentUserName = normalizeName(currentUserName);
        LinkedHashSet<String> owners = new LinkedHashSet<>();
        if (StringUtils.hasText(normalizedCurrentUserName)) {
            owners.add(normalizedCurrentUserName);
        }

        UserEntity currentUser = findUser(normalizedCurrentUserName);
        if (hasAnyPosition(currentUser, POSITION_SYSTEM_ADMIN, POSITION_GENERAL_MANAGER)) {
            return Set.of(UserDataPermissionService.ALL_USERS_TOKEN);
        }
        if (hasPosition(currentUser, POSITION_DEPARTMENT_MANAGER)) {
            owners.addAll(findDepartmentOwners(currentUser.getDepartmentCode()));
        }

        UserDataPermissionEntity entity = findPermission(normalizedCurrentUserName, masterTableName);
        if (entity == null) {
            return owners;
        }

        Set<String> targets = parseTargets(entity.getViewTargets());
        if (containsAllUsersToken(targets)) {
            return Set.of(UserDataPermissionService.ALL_USERS_TOKEN);
        }
        owners.addAll(targets);
        return owners;
    }

    @Override
    public boolean canView(String currentUserName, String masterTableName, String ownerName) {
        return canAccess(currentUserName, masterTableName, ownerName, AccessType.VIEW);
    }

    @Override
    public boolean canEdit(String currentUserName, String masterTableName, String ownerName) {
        return canAccess(currentUserName, masterTableName, ownerName, AccessType.EDIT);
    }

    private void ensureUnique(String name, String masterTableName, Integer currentId) {
        UserDataPermissionEntity duplicate = userDataPermissionMapper.findByNameAndTableName(name, masterTableName);
        if (duplicate != null && !Objects.equals(duplicate.getId(), currentId)) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "User data permission already exists: " + name + " / " + masterTableName);
        }
    }

    private UserDataPermissionEntity requireById(Integer id) {
        UserDataPermissionEntity entity = userDataPermissionMapper.findById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "User data permission not found: " + id);
        }
        return entity;
    }

    private UserDataPermissionEntity findPermission(String currentUserName, String masterTableName) {
        if (!StringUtils.hasText(currentUserName) || !StringUtils.hasText(masterTableName)) {
            return null;
        }
        return userDataPermissionMapper.findByNameAndTableName(currentUserName.trim(), masterTableName.trim());
    }

    private boolean canAccess(String currentUserName, String masterTableName, String ownerName, AccessType accessType) {
        String normalizedCurrentUserName = normalizeName(currentUserName);
        String normalizedOwnerName = normalizeName(ownerName);
        if (!StringUtils.hasText(normalizedCurrentUserName) || !StringUtils.hasText(normalizedOwnerName)) {
            return false;
        }
        if (normalizedCurrentUserName.equals(normalizedOwnerName)) {
            return true;
        }

        if (accessType == AccessType.VIEW) {
            UserEntity currentUser = findUser(normalizedCurrentUserName);
            if (hasAnyPosition(currentUser, POSITION_SYSTEM_ADMIN, POSITION_GENERAL_MANAGER)) {
                return true;
            }
            if (hasPosition(currentUser, POSITION_DEPARTMENT_MANAGER)) {
                UserEntity ownerUser = findUser(normalizedOwnerName);
                if (ownerUser != null
                        && StringUtils.hasText(currentUser.getDepartmentCode())
                        && StringUtils.hasText(ownerUser.getDepartmentCode())
                        && currentUser.getDepartmentCode().trim().equals(ownerUser.getDepartmentCode().trim())) {
                    return true;
                }
            }
        }

        UserDataPermissionEntity entity = findPermission(normalizedCurrentUserName, masterTableName);
        if (entity == null) {
            return false;
        }

        Set<String> targets = accessType == AccessType.VIEW
                ? parseTargets(entity.getViewTargets())
                : parseTargets(entity.getEditTargets());
        if (containsAllUsersToken(targets)) {
            return true;
        }
        return targets.contains(normalizedOwnerName);
    }

    private Set<String> parseTargets(String rawTargets) {
        LinkedHashSet<String> names = new LinkedHashSet<>();
        if (!StringUtils.hasText(rawTargets)) {
            return names;
        }

        Arrays.stream(rawTargets.split("[\\uFF1B;\\u3001,\\uFF0C]"))
                .map(this::normalizeName)
                .filter(StringUtils::hasText)
                .forEach(names::add);
        return names;
    }

    private boolean containsAllUsersToken(Set<String> targets) {
        return targets.stream().anyMatch(ALL_USERS_TOKENS::contains);
    }

    private UserEntity findUser(String userName) {
        if (!StringUtils.hasText(userName)) {
            return null;
        }
        return userMapper.findByName(userName);
    }

    private Set<String> findDepartmentOwners(String departmentCode) {
        if (!StringUtils.hasText(departmentCode)) {
            return Set.of();
        }
        return userMapper.findNamesByDepartmentCode(departmentCode.trim()).stream()
                .map(this::normalizeName)
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private boolean hasAnyPosition(UserEntity user, String... positions) {
        if (user == null || positions == null) {
            return false;
        }
        Set<String> currentPositions = parsePositions(user.getPosition());
        for (String position : positions) {
            if (currentPositions.contains(position)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasPosition(UserEntity user, String position) {
        return hasAnyPosition(user, position);
    }

    private Set<String> parsePositions(String rawPositions) {
        LinkedHashSet<String> positions = new LinkedHashSet<>();
        if (!StringUtils.hasText(rawPositions)) {
            return positions;
        }
        Arrays.stream(rawPositions.split(","))
                .map(this::normalizeName)
                .filter(StringUtils::hasText)
                .forEach(positions::add);
        return positions;
    }

    private String normalizeName(String name) {
        return name == null ? null : name.trim();
    }

    private UserDataPermissionEntity toEntity(UserDataPermissionUpsertRequest request) {
        UserDataPermissionEntity entity = new UserDataPermissionEntity();
        entity.setName(request.getName());
        entity.setMasterTableName(request.getMasterTableName());
        entity.setMasterTableAlias(request.getMasterTableAlias());
        entity.setEditTargets(request.getEditTargets());
        entity.setViewTargets(request.getViewTargets());
        entity.setAllowApprove(request.getAllowApprove());
        return entity;
    }

    private void mergeForUpdate(UserDataPermissionEntity existing, UserDataPermissionEntity target) {
        if (target.getMasterTableAlias() == null) { target.setMasterTableAlias(existing.getMasterTableAlias()); }
        if (target.getEditTargets() == null) { target.setEditTargets(existing.getEditTargets()); }
        if (target.getViewTargets() == null) { target.setViewTargets(existing.getViewTargets()); }
        if (target.getAllowApprove() == null) { target.setAllowApprove(existing.getAllowApprove()); }
    }

    private UserDataPermissionResponse toResponse(UserDataPermissionEntity entity) {
        UserDataPermissionResponse response = new UserDataPermissionResponse();
        response.setId(entity.getId());
        response.setName(entity.getName());
        response.setMasterTableName(entity.getMasterTableName());
        response.setMasterTableAlias(entity.getMasterTableAlias());
        response.setEditTargets(entity.getEditTargets());
        response.setViewTargets(entity.getViewTargets());
        response.setAllowApprove(entity.getAllowApprove());
        return response;
    }

    private enum AccessType {
        VIEW,
        EDIT
    }
}
