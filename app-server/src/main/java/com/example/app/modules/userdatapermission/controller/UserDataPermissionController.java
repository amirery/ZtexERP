package com.example.app.modules.userdatapermission.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.userdatapermission.dto.CreateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UpdateUserDataPermissionRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionQueryRequest;
import com.example.app.modules.userdatapermission.dto.UserDataPermissionResponse;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;

import jakarta.validation.Valid;

@Validated
@RestController
@RequestMapping("/api/user-data-permissions")
public class UserDataPermissionController {

    private final UserDataPermissionService userDataPermissionService;

    public UserDataPermissionController(UserDataPermissionService userDataPermissionService) {
        this.userDataPermissionService = userDataPermissionService;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserDataPermissionResponse>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "姓名", required = false) String name,
            @RequestParam(value = "主表表名", required = false) String masterTableName,
            @RequestParam(value = "主表别名", required = false) String masterTableAlias,
            @RequestParam(value = "允许审批", required = false) Boolean allowApprove) {
        UserDataPermissionQueryRequest query = new UserDataPermissionQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setName(name);
        query.setMasterTableName(masterTableName);
        query.setMasterTableAlias(masterTableAlias);
        query.setAllowApprove(allowApprove);
        return ApiResponse.ok(userDataPermissionService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDataPermissionResponse> getById(@PathVariable("id") Integer id) {
        return ApiResponse.ok(userDataPermissionService.getById(id));
    }

    @PostMapping
    public ApiResponse<UserDataPermissionResponse> create(@Valid @RequestBody CreateUserDataPermissionRequest request) {
        return ApiResponse.ok(userDataPermissionService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserDataPermissionResponse> update(@PathVariable("id") Integer id,
                                                          @Valid @RequestBody UpdateUserDataPermissionRequest request) {
        return ApiResponse.ok(userDataPermissionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Integer id) {
        userDataPermissionService.delete(id);
        return ApiResponse.okMessage("User data permission deleted");
    }
}
