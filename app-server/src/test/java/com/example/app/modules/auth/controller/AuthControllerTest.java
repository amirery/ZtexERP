package com.example.app.modules.auth.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.app.common.web.BusinessException;
import com.example.app.common.web.GlobalExceptionHandler;
import com.example.app.modules.auth.dto.LoginRequest;
import com.example.app.modules.auth.dto.LoginResponse;
import com.example.app.modules.auth.dto.LoginUserResponse;
import com.example.app.modules.auth.service.AuthService;

class AuthControllerTest {

    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = Mockito.mock(AuthService.class);
        AuthController controller = new AuthController(authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void loginReturnsTokenAndUser() throws Exception {
        when(authService.login(any(LoginRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u767b\\u5f55\\u540d":"1001",
                                  "\\u5bc6\\u7801":"secret"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user['\u7f16\u53f7']").value("1001"))
                .andExpect(jsonPath("$.data.user['\u59d3\u540d']").value("\u5f20\u4e09"))
                .andExpect(jsonPath("$.data.user['\u83dc\u5355\u6743\u9650']").value("encoded-menu"));
    }

    @Test
    void loginValidatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u767b\\u5f55\\u540d":""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void loginInvalidPasswordReturns401() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BusinessException(HttpStatus.UNAUTHORIZED, "Invalid login name or password"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u767b\\u5f55\\u540d":"1001",
                                  "\\u5bc6\\u7801":"wrong"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid login name or password"));
    }

    private LoginResponse sampleResponse() {
        LoginUserResponse user = new LoginUserResponse();
        user.setCode("1001");
        user.setName("\u5f20\u4e09");
        user.setDepartmentCode("01");
        user.setDepartmentName("\u4e1a\u52a1\u90e8");
        user.setStatus("\u5728\u804c");
        user.setMenuPermission("encoded-menu");

        LoginResponse response = new LoginResponse();
        response.setToken("mock-token");
        response.setTokenType("Bearer");
        response.setUser(user);
        return response;
    }
}
