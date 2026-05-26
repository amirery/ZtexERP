package com.example.app.modules.auth.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.app.common.security.CustomPasswordCodec;
import com.example.app.common.web.BusinessException;
import com.example.app.modules.auth.dto.LoginRequest;
import com.example.app.modules.auth.dto.LoginResponse;
import com.example.app.modules.user.domain.UserEntity;
import com.example.app.modules.user.mapper.UserMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class AuthServiceImplTest {

    private UserMapper userMapper;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userMapper = Mockito.mock(UserMapper.class);
        authService = new AuthServiceImpl(userMapper);
    }

    @Test
    void loginSupportsEncodedStoredPassword() {
        UserEntity user = sampleUser();
        user.setPassword(CustomPasswordCodec.encode("secret"));
        when(userMapper.findByCode("1001")).thenReturn(user);

        LoginRequest request = new LoginRequest();
        request.setLoginName("1001");
        request.setPassword("secret");

        LoginResponse response = authService.login(request);

        assertNotNull(response.getToken());
        assertTrue(response.getToken().startsWith("mock-user:\u5f20\u4e09:"));
        assertEquals("Bearer", response.getTokenType());
        assertEquals("1001", response.getUser().getCode());
    }

    @Test
    void loginSupportsPlainStoredPassword() {
        UserEntity user = sampleUser();
        user.setPassword("secret");
        when(userMapper.findByCode("1001")).thenReturn(user);

        LoginRequest request = new LoginRequest();
        request.setLoginName("1001");
        request.setPassword("secret");

        LoginResponse response = authService.login(request);

        assertEquals("\u5f20\u4e09", response.getUser().getName());
    }

    @Test
    void loginFailsWhenPasswordDoesNotMatch() {
        UserEntity user = sampleUser();
        user.setPassword(CustomPasswordCodec.encode("secret"));
        when(userMapper.findByCode("1001")).thenReturn(user);

        LoginRequest request = new LoginRequest();
        request.setLoginName("1001");
        request.setPassword("wrong");

        assertThrows(BusinessException.class, () -> authService.login(request));
    }

    @Test
    void loginFallsBackToUserNameLookup() {
        UserEntity user = sampleUser();
        user.setPassword(CustomPasswordCodec.encode("secret"));
        when(userMapper.findByCode("\u5f20\u4e09")).thenReturn(null);
        when(userMapper.findByName("\u5f20\u4e09")).thenReturn(user);

        LoginRequest request = new LoginRequest();
        request.setLoginName("\u5f20\u4e09");
        request.setPassword("secret");

        LoginResponse response = authService.login(request);

        assertEquals("\u5f20\u4e09", response.getUser().getName());
    }

    private UserEntity sampleUser() {
        UserEntity user = new UserEntity();
        user.setCode("1001");
        user.setName("\u5f20\u4e09");
        user.setDepartmentCode("01");
        user.setDepartmentName("\u4e1a\u52a1\u90e8");
        user.setStatus("\u5728\u804c");
        return user;
    }
}
