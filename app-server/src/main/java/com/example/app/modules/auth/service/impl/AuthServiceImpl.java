package com.example.app.modules.auth.service.impl;

import com.example.app.common.security.CustomPasswordCodec;
import com.example.app.common.security.RequestHeaderCurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.modules.auth.dto.LoginRequest;
import com.example.app.modules.auth.dto.LoginResponse;
import com.example.app.modules.auth.dto.LoginUserResponse;
import com.example.app.modules.auth.service.AuthService;
import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.mapper.UserMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    public AuthServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        UserEntity user = findUser(request.getLoginName());
        if (user == null || !StringUtils.hasText(user.getPassword())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid login name or password");
        }
        if (!CustomPasswordCodec.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid login name or password");
        }

        LoginResponse response = new LoginResponse();
        response.setToken(RequestHeaderCurrentUserService.MOCK_USER_TOKEN_PREFIX + encodeUserName(user.getName()));
        response.setTokenType("Bearer");
        response.setUser(toUserResponse(user));
        return response;
    }

    private UserEntity findUser(String loginName) {
        UserEntity user = userMapper.findByCode(loginName);
        if (user != null) {
            return user;
        }
        return userMapper.findByName(loginName);
    }

    private LoginUserResponse toUserResponse(UserEntity user) {
        LoginUserResponse response = new LoginUserResponse();
        response.setCode(user.getCode());
        response.setName(user.getName());
        response.setDepartmentCode(user.getDepartmentCode());
        response.setDepartmentName(user.getDepartmentName());
        response.setStatus(user.getStatus());
        response.setMenuPermission(user.getMenuPermission());
        return response;
    }

    private String encodeUserName(String userName) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(userName.getBytes(StandardCharsets.UTF_8));
    }
}
