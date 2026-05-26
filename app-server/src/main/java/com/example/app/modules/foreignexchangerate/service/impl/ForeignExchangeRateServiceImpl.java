package com.example.app.modules.foreignexchangerate.service.impl;

import com.example.app.modules.foreignexchangerate.mapper.ForeignExchangeRateMapper;
import com.example.app.modules.foreignexchangerate.service.ForeignExchangeRateService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ForeignExchangeRateServiceImpl implements ForeignExchangeRateService {

    private final ForeignExchangeRateMapper foreignExchangeRateMapper;

    public ForeignExchangeRateServiceImpl(ForeignExchangeRateMapper foreignExchangeRateMapper) {
        this.foreignExchangeRateMapper = foreignExchangeRateMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return foreignExchangeRateMapper.findAll();
    }
}
