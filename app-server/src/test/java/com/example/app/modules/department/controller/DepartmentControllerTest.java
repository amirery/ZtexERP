package com.example.app.modules.department.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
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
import com.example.app.modules.department.dto.CreateDepartmentRequest;
import com.example.app.modules.department.dto.DepartmentResponse;
import com.example.app.modules.department.dto.UpdateDepartmentRequest;
import com.example.app.modules.department.service.DepartmentService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class DepartmentControllerTest {

    private DepartmentService departmentService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        departmentService = Mockito.mock(DepartmentService.class);
        DepartmentController controller = new DepartmentController(departmentService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listReturnsPagedDepartments() throws Exception {
        when(departmentService.list(any())).thenReturn(new PageResponse<>(List.of(sampleDepartment("D001", "\u4e1a\u52a1\u90e8")), 1, 1, 10));

        mockMvc.perform(get("/api/departments")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("\u90e8\u95e8\u540d\u79f0", "\u4e1a\u52a1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0]['\u90e8\u95e8\u540d\u79f0']").value("\u4e1a\u52a1\u90e8"));
    }

    @Test
    void getByCodeReturnsDepartment() throws Exception {
        when(departmentService.getByCode("D001")).thenReturn(sampleDepartment("D001", "\u4e1a\u52a1\u90e8"));

        mockMvc.perform(get("/api/departments/{departmentCode}", "D001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u90e8\u95e8\u7f16\u53f7']").value("D001"))
                .andExpect(jsonPath("$.data['\u90e8\u95e8\u540d\u79f0']").value("\u4e1a\u52a1\u90e8"));
    }

    @Test
    void createReturnsCreatedDepartment() throws Exception {
        when(departmentService.create(any(CreateDepartmentRequest.class)))
                .thenReturn(sampleDepartment("D001", "\u4e1a\u52a1\u90e8"));

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u90e8\\u95e8\\u7f16\\u53f7":"D001",
                                  "\\u90e8\\u95e8\\u540d\\u79f0":"\\u4e1a\\u52a1\\u90e8"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u90e8\u95e8\u7f16\u53f7']").value("D001"));
    }

    @Test
    void createValidatesRequiredFields() throws Exception {
        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u90e8\\u95e8\\u540d\\u79f0":"\\u4e1a\\u52a1\\u90e8"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void updateSupportsRename() throws Exception {
        when(departmentService.update(eq("D001"), any(UpdateDepartmentRequest.class)))
                .thenReturn(sampleDepartment("D001", "\u56fd\u9645\u4e1a\u52a1\u90e8"));

        mockMvc.perform(put("/api/departments/{departmentCode}", "D001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u90e8\\u95e8\\u540d\\u79f0":"\\u56fd\\u9645\\u4e1a\\u52a1\\u90e8"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data['\u90e8\u95e8\u540d\u79f0']").value("\u56fd\u9645\u4e1a\u52a1\u90e8"));
    }

    @Test
    void updateCodeConflictReturns409() throws Exception {
        when(departmentService.update(eq("D001"), any(UpdateDepartmentRequest.class)))
                .thenThrow(new BusinessException(HttpStatus.CONFLICT, "Department code already exists: D002"));

        mockMvc.perform(put("/api/departments/{departmentCode}", "D001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u90e8\\u95e8\\u7f16\\u53f7":"D002"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Department code already exists: D002"));
    }

    @Test
    void updateNameConflictReturns409() throws Exception {
        when(departmentService.update(eq("D001"), any(UpdateDepartmentRequest.class)))
                .thenThrow(new BusinessException(HttpStatus.CONFLICT, "Department name already exists: \u7814\u53d1\u90e8"));

        mockMvc.perform(put("/api/departments/{departmentCode}", "D001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "\\u90e8\\u95e8\\u540d\\u79f0":"\\u7814\\u53d1\\u90e8"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Department name already exists: \u7814\u53d1\u90e8"));
    }

    @Test
    void deleteReturnsSuccessMessage() throws Exception {
        doNothing().when(departmentService).delete("D001");

        mockMvc.perform(delete("/api/departments/{departmentCode}", "D001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Department deleted"));
    }

    @Test
    void deleteMissingDepartmentReturns404() throws Exception {
        Mockito.doThrow(new BusinessException(HttpStatus.NOT_FOUND, "Department not found: D001"))
                .when(departmentService).delete("D001");

        mockMvc.perform(delete("/api/departments/{departmentCode}", "D001"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Department not found: D001"));
    }

    private DepartmentResponse sampleDepartment(String departmentCode, String departmentName) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(1);
        response.setDepartmentCode(departmentCode);
        response.setDepartmentName(departmentName);
        response.setEnglishName("Sales");
        response.setChineseAddress("\u4e0a\u6d77");
        response.setEnglishAddress("Shanghai");
        response.setManager("\u5f20\u4e09");
        return response;
    }
}
