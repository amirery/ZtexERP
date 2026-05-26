package com.example.app.modules.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @JsonProperty("登录名")
    @JsonAlias({"username", "loginName"})
    @NotBlank(message = "登录名 must not be blank")
    private String loginName;

    @JsonProperty("密码")
    @JsonAlias({"password"})
    @NotBlank(message = "密码 must not be blank")
    private String password;

    public String getLoginName() {
        return loginName;
    }

    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
