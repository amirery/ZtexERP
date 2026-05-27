package com.example.app.modules.companyname.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.app.modules.companyname.mapper.CompanyNameMapper;
import com.example.app.modules.companyname.service.CompanyNameService;

@Service
public class CompanyNameServiceImpl implements CompanyNameService {

    private final CompanyNameMapper companyNameMapper;

    public CompanyNameServiceImpl(CompanyNameMapper companyNameMapper) {
        this.companyNameMapper = companyNameMapper;
    }

@Override
public List<Map<String, Object>> list(Map<String, Object> params) {
    System.out.println(params + "111");
    System.out.println(companyNameMapper.findAll(params));
    return companyNameMapper.findAll(params);
}
}
