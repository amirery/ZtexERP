package com.example.app.modules.system.controller;

import com.example.app.common.web.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/system")
public class ValidationController {

    @PostMapping("/echo")
    public ApiResponse<EchoRequest> echo(@Valid @RequestBody EchoRequest request) {
        return ApiResponse.ok(request);
    }

    public record EchoRequest(@NotBlank(message = "message must not be blank") String message) {
    }
}
