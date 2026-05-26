package com.example.app.modules.destinationport.service.impl;

import com.example.app.modules.destinationport.mapper.DestinationPortMapper;
import com.example.app.modules.destinationport.service.DestinationPortService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DestinationPortServiceImpl implements DestinationPortService {

    private final DestinationPortMapper destinationPortMapper;

    public DestinationPortServiceImpl(DestinationPortMapper destinationPortMapper) {
        this.destinationPortMapper = destinationPortMapper;
    }

    @Override
    public List<Map<String, Object>> list() {
        return destinationPortMapper.findAll();
    }
}
