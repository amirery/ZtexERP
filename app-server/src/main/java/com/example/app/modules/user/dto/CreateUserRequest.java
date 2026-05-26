package com.example.app.modules.user.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateUserRequest extends UserUpsertRequest {

    @Override
    @NotBlank(message = "编号不能为空")
    public String getCode() {
        return super.getCode();
    }

    @Override
    @NotBlank(message = "姓名不能为空")
    public String getName() {
        return super.getName();
    }
}
