package com.example.app.modules.user.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.user.dto.CreateUserRequest;
import com.example.app.modules.user.dto.UpdateUserRequest;
import com.example.app.modules.user.dto.UserMetadataResponse;
import com.example.app.modules.user.dto.UserQueryRequest;
import com.example.app.modules.user.dto.UserResponse;
import com.example.app.modules.user.service.UserService;
import jakarta.validation.Valid;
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

@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<PageResponse<UserResponse>> list(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "code", required = false) String code,
            @RequestParam(value = "编号", required = false) String codeCn,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "姓名", required = false) String nameCn,
            @RequestParam(value = "departmentName", required = false) String departmentName,
            @RequestParam(value = "部门名称", required = false) String departmentNameCn,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "状态", required = false) String statusCn) {
        UserQueryRequest query = new UserQueryRequest();
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setCode(firstNonBlank(code, codeCn));
        query.setName(firstNonBlank(name, nameCn));
        query.setDepartmentName(firstNonBlank(departmentName, departmentNameCn));
        query.setStatus(firstNonBlank(status, statusCn));
        return ApiResponse.ok(userService.list(query));
    }

    @GetMapping("/metadata")
    public ApiResponse<UserMetadataResponse> metadata() {
        return ApiResponse.ok(userService.getMetadata());
    }

    @GetMapping("/{name}")
    public ApiResponse<UserResponse> getByName(@PathVariable("name") String name) {
        return ApiResponse.ok(userService.getByName(name));
    }

    @PostMapping
    public ApiResponse<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.ok(userService.create(request));
    }

    @PutMapping("/{name}")
    public ApiResponse<UserResponse> update(@PathVariable("name") String oldName,
                                            @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok(userService.update(oldName, request));
    }

    @DeleteMapping("/{name}")
    public ApiResponse<Void> delete(@PathVariable("name") String name) {
        userService.delete(name);
        return ApiResponse.okMessage("用户删除成功");
    }

    private String firstNonBlank(String preferred, String fallback) {
        if (preferred != null && !preferred.isBlank()) {
            return preferred;
        }
        if (fallback != null && !fallback.isBlank()) {
            return fallback;
        }
        return null;
    }
}
