package com.example.app.modules.shippingport.service.impl;

import com.example.app.modules.shippingport.mapper.ShippingPortMapper;
import com.example.app.modules.shippingport.service.ShippingPortService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ShippingPortServiceImpl implements ShippingPortService {

    private final ShippingPortMapper shippingPortMapper;

    public ShippingPortServiceImpl(ShippingPortMapper shippingPortMapper) {
        this.shippingPortMapper = shippingPortMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return shippingPortMapper.findAll();
    }
}
