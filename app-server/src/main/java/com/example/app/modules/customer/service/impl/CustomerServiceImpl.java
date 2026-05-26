package com.example.app.modules.customer.service.impl;

import com.example.app.modules.customer.mapper.CustomerMapper;
import com.example.app.modules.customer.service.CustomerService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return customerMapper.findAll();
    }
}
