package com.example.app.modules.user.service;

import com.example.app.common.web.PageResponse;
import com.example.app.modules.user.dto.CreateUserRequest;
import com.example.app.modules.user.dto.UpdateUserRequest;
import com.example.app.modules.user.dto.UserMetadataResponse;
import com.example.app.modules.user.dto.UserQueryRequest;
import com.example.app.modules.user.dto.UserResponse;

public interface UserService {

    PageResponse<UserResponse> list(UserQueryRequest query);

    UserMetadataResponse getMetadata();

    UserResponse getByName(String name);

    UserResponse create(CreateUserRequest request);

    UserResponse update(String oldName, UpdateUserRequest request);

    void delete(String name);
}
