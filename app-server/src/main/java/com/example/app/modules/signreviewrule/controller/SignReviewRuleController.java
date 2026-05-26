package com.example.app.modules.signreviewrule.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.signreviewrule.service.SignReviewRuleService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sign-review-rules")
public class SignReviewRuleController {

    private final SignReviewRuleService signReviewRuleService;

    public SignReviewRuleController(SignReviewRuleService signReviewRuleService) {
        this.signReviewRuleService = signReviewRuleService;
    }

    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.ok(signReviewRuleService.list());
    }
}
