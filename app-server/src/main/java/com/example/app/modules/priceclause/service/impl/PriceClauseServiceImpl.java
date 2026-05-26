package com.example.app.modules.priceclause.service.impl;

import com.example.app.modules.priceclause.mapper.PriceClauseMapper;
import com.example.app.modules.priceclause.service.PriceClauseService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PriceClauseServiceImpl implements PriceClauseService {

    private final PriceClauseMapper priceClauseMapper;

    public PriceClauseServiceImpl(PriceClauseMapper priceClauseMapper) {
        this.priceClauseMapper = priceClauseMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return priceClauseMapper.findAll();
    }
}
