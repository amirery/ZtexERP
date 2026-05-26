package com.example.app.modules.suppliersurvey.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.app.common.security.CurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.suppliersurvey.dto.SupplierSurveyQueryRequest;
import com.example.app.modules.suppliersurvey.mapper.SupplierSurveyMapper;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

class SupplierSurveyServiceImplTest {

    private SupplierSurveyMapper supplierSurveyMapper;
    private UserDataPermissionService userDataPermissionService;
    private CurrentUserService currentUserService;
    private SupplierSurveyServiceImpl supplierSurveyService;

    @BeforeEach
    void setUp() {
        supplierSurveyMapper = Mockito.mock(SupplierSurveyMapper.class);
        userDataPermissionService = Mockito.mock(UserDataPermissionService.class);
        currentUserService = Mockito.mock(CurrentUserService.class);
        supplierSurveyService = new SupplierSurveyServiceImpl(
                supplierSurveyMapper,
                userDataPermissionService,
                currentUserService);
        when(currentUserService.getCurrentUserName()).thenReturn("蔡温茹");
    }

    @Test
    void listAppliesViewableOwnerFilter() {
        SupplierSurveyQueryRequest query = new SupplierSurveyQueryRequest();
        when(userDataPermissionService.getViewableOwners("蔡温茹", "供应商调查表"))
                .thenReturn(Set.of("蔡温茹", "傅敬如"));
        when(supplierSurveyMapper.count(any())).thenReturn(1L);
        when(supplierSurveyMapper.findPage(any(), eq(0), eq(10)))
                .thenReturn(List.of(record(1, "蔡温茹", "GYS001")));

        PageResponse<Map<String, Object>> response = supplierSurveyService.list(query);

        assertEquals(1L, response.total());
        ArgumentCaptor<SupplierSurveyQueryRequest> captor = ArgumentCaptor.forClass(SupplierSurveyQueryRequest.class);
        verify(supplierSurveyMapper).count(captor.capture());
        assertEquals(Set.of("蔡温茹", "傅敬如"), captor.getValue().getViewableOwnerNames());
    }

    @Test
    void listReturnsEmptyPageWhenNoViewableOwners() {
        SupplierSurveyQueryRequest query = new SupplierSurveyQueryRequest();
        query.setPageNum(2);
        query.setPageSize(20);
        when(userDataPermissionService.getViewableOwners("蔡温茹", "供应商调查表"))
                .thenReturn(Set.of());

        PageResponse<Map<String, Object>> response = supplierSurveyService.list(query);

        assertEquals(0L, response.total());
        assertEquals(2, response.pageNum());
        assertEquals(20, response.pageSize());
        verify(supplierSurveyMapper, Mockito.never()).count(any());
    }

    @Test
    void getByIdRejectsUnauthorizedOwner() {
        when(supplierSurveyMapper.findById(1)).thenReturn(record(1, "傅敬如", "GYS001"));
        when(userDataPermissionService.canView("蔡温茹", "供应商调查表", "傅敬如")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> supplierSurveyService.getById(1));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void createDefaultsOwnerToCurrentUserAndChecksEditPermission() {
        Map<String, Object> request = new LinkedHashMap<>();
        request.put("供应商ID", "GYS001");
        when(userDataPermissionService.canEdit("蔡温茹", "供应商调查表", "蔡温茹")).thenReturn(true);
        when(supplierSurveyMapper.findBySupplierId("GYS001")).thenReturn(null);
        doNothing().when(supplierSurveyMapper).insert(any());
        when(supplierSurveyMapper.findById(88)).thenReturn(record(88, "蔡温茹", "GYS001"));
        when(userDataPermissionService.canView("蔡温茹", "供应商调查表", "蔡温茹")).thenReturn(true);

        Map<String, Object> response = supplierSurveyService.create(request);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(supplierSurveyMapper).insert(captor.capture());
        assertEquals("蔡温茹", captor.getValue().get("业务员名称"));
        assertSame("蔡温茹", response.get("业务员名称"));
    }

    @Test
    void updateRequiresEditPermissionForOldAndNewOwner() {
        Map<String, Object> existing = record(3, "蔡温茹", "GYS003");
        when(supplierSurveyMapper.findById(3)).thenReturn(existing);
        when(userDataPermissionService.canEdit("蔡温茹", "供应商调查表", "蔡温茹")).thenReturn(true);
        when(userDataPermissionService.canEdit("蔡温茹", "供应商调查表", "傅敬如")).thenReturn(false);

        Map<String, Object> request = new LinkedHashMap<>();
        request.put("业务员名称", "傅敬如");

        BusinessException exception = assertThrows(BusinessException.class, () -> supplierSurveyService.update(3, request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void deleteRequiresEditPermission() {
        when(supplierSurveyMapper.findById(5)).thenReturn(record(5, "傅敬如", "GYS005"));
        when(userDataPermissionService.canEdit("蔡温茹", "供应商调查表", "傅敬如")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> supplierSurveyService.delete(5));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    private Map<String, Object> record(int id, String ownerName, String supplierId) {
        Map<String, Object> record = new LinkedHashMap<>();
        record.put("ID", id);
        record.put("业务员名称", ownerName);
        record.put("供应商ID", supplierId);
        return record;
    }
}
