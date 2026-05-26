package com.example.app.modules.customerdevelopmenttrack.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateCustomerDevelopmentTrackRequest extends CustomerDevelopmentTrackUpsertRequest {

    @Override
    @NotBlank(message = "客户ID不能为空")
    public String getCustomerId() {
        return super.getCustomerId();
    }
}
