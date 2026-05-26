package com.example.app.modules.signreviewrule.service.impl;

import com.example.app.modules.signreviewrule.mapper.SignReviewRuleMapper;
import com.example.app.modules.signreviewrule.service.SignReviewRuleService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class SignReviewRuleServiceImpl implements SignReviewRuleService {

    private final SignReviewRuleMapper signReviewRuleMapper;

    public SignReviewRuleServiceImpl(SignReviewRuleMapper signReviewRuleMapper) {
        this.signReviewRuleMapper = signReviewRuleMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return signReviewRuleMapper.findAll();
    }
}
