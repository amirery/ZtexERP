package com.example.app.modules.exportcontract.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import com.example.app.modules.exportcontract.domain.ExportContractEntity;
import com.example.app.modules.exportcontract.dto.CreateExportContractRequest;
import com.example.app.modules.exportcontract.dto.ExportContractQueryRequest;
import com.example.app.modules.exportcontract.dto.ExportContractResponse;
import com.example.app.modules.exportcontract.dto.UpdateExportContractRequest;
import com.example.app.modules.exportcontract.mapper.ExportContractMapper;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;

class ExportContractServiceImplTest {

    private static final String CURRENT_USER = "\u8521\u6e29\u8339";
    private static final String MASTER_TABLE_NAME = "\u5916\u9500\u5408\u540c";

    private ExportContractMapper exportContractMapper;
    private UserDataPermissionService userDataPermissionService;
    private CurrentUserService currentUserService;
    private ExportContractServiceImpl exportContractService;

    @BeforeEach
    void setUp() {
        exportContractMapper = Mockito.mock(ExportContractMapper.class);
        userDataPermissionService = Mockito.mock(UserDataPermissionService.class);
        currentUserService = Mockito.mock(CurrentUserService.class);
        exportContractService = new ExportContractServiceImpl(
                exportContractMapper,
                userDataPermissionService,
                currentUserService);
        when(currentUserService.getCurrentUserName()).thenReturn(CURRENT_USER);
    }

    @Test
    void listAppliesViewableOwnerFilter() {
        ExportContractQueryRequest query = new ExportContractQueryRequest();
        when(userDataPermissionService.getViewableOwners(CURRENT_USER, MASTER_TABLE_NAME))
                .thenReturn(Set.of(CURRENT_USER, "\u4f55\u6e05\u6885"));
        when(exportContractMapper.count(any())).thenReturn(1L);
        when(exportContractMapper.findPage(any(), eq(0), eq(10)))
                .thenReturn(List.of(contract(1, "EC001", CURRENT_USER)));

        PageResponse<ExportContractResponse> response = exportContractService.list(query);

        assertEquals(1L, response.total());
        ArgumentCaptor<ExportContractQueryRequest> captor = ArgumentCaptor.forClass(ExportContractQueryRequest.class);
        verify(exportContractMapper).count(captor.capture());
        assertEquals(Set.of(CURRENT_USER, "\u4f55\u6e05\u6885"), captor.getValue().getViewableOwnerNames());
    }

    @Test
    void listReturnsEmptyPageWhenNoViewableOwners() {
        ExportContractQueryRequest query = new ExportContractQueryRequest();
        query.setPageNum(2);
        query.setPageSize(20);
        when(userDataPermissionService.getViewableOwners(CURRENT_USER, MASTER_TABLE_NAME)).thenReturn(Set.of());

        PageResponse<ExportContractResponse> response = exportContractService.list(query);

        assertEquals(0L, response.total());
        assertEquals(2, response.pageNum());
        assertEquals(20, response.pageSize());
        verify(exportContractMapper, Mockito.never()).count(any());
    }

    @Test
    void getByIdRejectsUnauthorizedOwner() {
        when(exportContractMapper.findById(1)).thenReturn(contract(1, "EC001", "\u4ed8\u989c\u5982"));
        when(userDataPermissionService.canView(CURRENT_USER, MASTER_TABLE_NAME, "\u4ed8\u989c\u5982"))
                .thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> exportContractService.getById(1));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void createDefaultsOwnerToCurrentUserAndChecksEditPermission() {
        CreateExportContractRequest request = new CreateExportContractRequest();
        request.setContractNo("EC001");
        when(userDataPermissionService.canEdit(CURRENT_USER, MASTER_TABLE_NAME, CURRENT_USER)).thenReturn(true);
        when(exportContractMapper.findByContractNo("EC001")).thenReturn(null);
        doNothing().when(exportContractMapper).insert(any());
        when(exportContractMapper.findById(88)).thenReturn(contract(88, "EC001", CURRENT_USER));
        when(userDataPermissionService.canView(CURRENT_USER, MASTER_TABLE_NAME, CURRENT_USER)).thenReturn(true);

        ExportContractResponse response = exportContractService.create(request);

        ArgumentCaptor<ExportContractEntity> captor = ArgumentCaptor.forClass(ExportContractEntity.class);
        verify(exportContractMapper).insert(captor.capture());
        assertEquals(CURRENT_USER, captor.getValue().getSalesmanName());
        assertSame(CURRENT_USER, response.getSalesmanName());
    }

    @Test
    void updateRequiresEditPermissionForOldAndNewOwner() {
        ExportContractEntity existing = contract(3, "EC003", CURRENT_USER);
        when(exportContractMapper.findById(3)).thenReturn(existing);
        when(userDataPermissionService.canEdit(CURRENT_USER, MASTER_TABLE_NAME, CURRENT_USER)).thenReturn(true);
        when(userDataPermissionService.canEdit(CURRENT_USER, MASTER_TABLE_NAME, "\u4ed8\u989c\u5982"))
                .thenReturn(false);

        UpdateExportContractRequest request = new UpdateExportContractRequest();
        request.setSalesmanName("\u4ed8\u989c\u5982");

        BusinessException exception = assertThrows(BusinessException.class, () -> exportContractService.update(3, request));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    @Test
    void deleteRequiresEditPermission() {
        when(exportContractMapper.findById(5)).thenReturn(contract(5, "EC005", "\u4ed8\u989c\u5982"));
        when(userDataPermissionService.canEdit(CURRENT_USER, MASTER_TABLE_NAME, "\u4ed8\u989c\u5982"))
                .thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> exportContractService.delete(5));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatus());
    }

    private ExportContractEntity contract(int id, String contractNo, String ownerName) {
        ExportContractEntity entity = new ExportContractEntity();
        entity.setId(id);
        entity.setContractNo(contractNo);
        entity.setSalesmanName(ownerName);
        return entity;
    }
}
