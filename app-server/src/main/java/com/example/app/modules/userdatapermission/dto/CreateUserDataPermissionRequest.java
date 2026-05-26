package com.example.app.modules.userdatapermission.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateUserDataPermissionRequest extends UserDataPermissionUpsertRequest {

    @Override
    @NotBlank(message = "姓名 must not be blank")
    public String getName() {
        return super.getName();
    }

    @Override
    @NotBlank(message = "主表表名 must not be blank")
    public String getMasterTableName() {
        return super.getMasterTableName();
    }
}
