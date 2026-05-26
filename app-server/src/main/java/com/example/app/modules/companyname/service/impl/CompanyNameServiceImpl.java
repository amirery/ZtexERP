package com.example.app.modules.companyname.service.impl;

import com.example.app.modules.companyname.mapper.CompanyNameMapper;
import com.example.app.modules.companyname.service.CompanyNameService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CompanyNameServiceImpl implements CompanyNameService {

    private final CompanyNameMapper companyNameMapper;

    public CompanyNameServiceImpl(CompanyNameMapper companyNameMapper) {
        this.companyNameMapper = companyNameMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return companyNameMapper.findAll();
    }
}
