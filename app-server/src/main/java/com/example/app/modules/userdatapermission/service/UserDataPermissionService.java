package com.example.app.modules.userdatapermission.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.userdatapermission.dto.CreateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UpdateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionQueryRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionResponse;
import java.util.Set;

public interface UserDataPermissionService {

    String ALL_USERS_TOKEN = "所有人员";

    PageResponse<UserDataPermissionResponse> list(UserDataPermissionQueryRequest query);

    UserDataPermissionResponse getById(Integer id);

    UserDataPermissionResponse create(CreateUserDataPermissionRequest request);

    UserDataPermissionResponse update(Integer id, UpdateUserDataPermissionRequest request);

    void delete(Integer id);

    Set<String> getViewableOwners(String currentUserName, String masterTableName);

    boolean canView(String currentUserName, String masterTableName, String ownerName);

    boolean canEdit(String currentUserName, String masterTableName, String ownerName);
}
