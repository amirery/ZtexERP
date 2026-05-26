package com.example.app.modules.user.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.app.common.web.BusinessException;
import com.example.app.common.web.GlobalExceptionHandler;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.user.dto.CreateUserRequest;
import com.example.app.modules.user.dto.UpdateUserRequest;
import com.example.app.modules.user.dto.UserQueryRequest;
import com.example.app.modules.user.dto.UserResponse;
import com.example.app.modules.user.service.UserService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerTest {

    private UserService userService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        UserController controller = new UserController(userService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listReturnsPagedUsers() throws Exception {
        when(userService.list(any())).thenReturn(new PageResponse<>(List.of(sampleUser("\u5f20\u4e09")), 1, 1, 10));

        mockMvc.perform(get("/api/users")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("\u59d3\u540d", "\u5f20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0]['\u59d3\u540d']").value("\u5f20\u4e09"));
    }

    @Test
    void listSupportsEnglishQueryParams() throws Exception {
        when(userService.list(any())).thenReturn(new PageResponse<>(List.of(sampleUser("\u5f20\u4e09")), 1, 1, 200));

        mockMvc.perform(get("/api/users")
                        .param("pageNum", "1")
                        .param("pageSize", "200")
                        .param("departmentCode", "999")
                        .param("status", "\u5728\u804c"))
                .andExpect(status().isOk());

        ArgumentCaptor<UserQueryRequest> captor = ArgumentCaptor.forClass(UserQueryRequest.class);
        verify(userService).list(captor.capture());
        UserQueryRequest query = captor.getValue();
        org.junit.jupiter.api.Assertions.assertEquals("999", query.getDepartmentCode());
        org.junit.jupiter.api.Assertions.assertEquals("\u5728\u804c", query.getStatus());
    }

    @Test
    void getByNameReturnsUser() throws Exception {
        when(userService.getByName("\u5f20\u4e09")).thenReturn(sampleUser("\u5f20\u4e09"));

        mockMvc.perform(get("/api/users/{name}", "\u5f20\u4e09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u59d3\u540d']").value("\u5f20\u4e09"))
                .andExpect(jsonPath("$.data['\u7f16\u53f7']").value("1001"));
    }

    @Test
    void createReturnsCreatedUser() throws Exception {
        when(userService.create(any(CreateUserRequest.class))).thenReturn(sampleUser("\u5f20\u4e09"));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u7f16\\u53f7":"1001",
                                  "\\u59d3\\u540d":"\\u5f20\\u4e09",
                                  "\\u90e8\\u95e8\\u540d\\u79f0":"\\u4e1a\\u52a1\\u90e8"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u59d3\u540d']").value("\u5f20\u4e09"));
    }

    @Test
    void createValidatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u59d3\\u540d":"\\u5f20\\u4e09"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void updateSupportsRename() throws Exception {
        when(userService.update(eq("\u5f20\u4e09"), any(UpdateUserRequest.class))).thenReturn(sampleUser("\u674e\u56db"));

        mockMvc.perform(put("/api/users/{name}", "\u5f20\u4e09")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u59d3\\u540d":"\\u674e\\u56db",
                                  "\\u7f16\\u53f7":"1001"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u59d3\u540d']").value("\u674e\u56db"));
    }

    @Test
    void updateNameConflictReturns409() throws Exception {
        when(userService.update(eq("\u5f20\u4e09"), any(UpdateUserRequest.class)))
                .thenThrow(new BusinessException(HttpStatus.CONFLICT, "User name already exists: \u674e\u56db"));

        mockMvc.perform(put("/api/users/{name}", "\u5f20\u4e09")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u59d3\\u540d":"\\u674e\\u56db",
                                  "\\u7f16\\u53f7":"1001"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("User name already exists: \u674e\u56db"));
    }

    @Test
    void deleteReturnsSuccessMessage() throws Exception {
        doNothing().when(userService).delete("\u5f20\u4e09");

        mockMvc.perform(delete("/api/users/{name}", "\u5f20\u4e09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted"));
    }

    @Test
    void deleteMissingUserReturns404() throws Exception {
        Mockito.doThrow(new BusinessException(HttpStatus.NOT_FOUND, "User not found: \u5f20\u4e09"))
                .when(userService).delete("\u5f20\u4e09");

        mockMvc.perform(delete("/api/users/{name}", "\u5f20\u4e09"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found: \u5f20\u4e09"));
    }

    private UserResponse sampleUser(String name) {
        UserResponse response = new UserResponse();
        response.setId(1);
        response.setCode("1001");
        response.setName(name);
        response.setDepartmentName("\u4e1a\u52a1\u90e8");
        response.setStatus("\u5728\u804c");
        response.setUpdatedTime(LocalDateTime.of(2026, 5, 16, 14, 0, 0));
        return response;
    }
}
