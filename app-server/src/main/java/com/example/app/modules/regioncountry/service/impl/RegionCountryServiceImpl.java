package com.example.app.modules.regioncountry.service.impl;

import com.example.app.modules.regioncountry.dto.RegionCountryResponse;
import com.example.app.modules.regioncountry.mapper.RegionCountryMapper;
import com.example.app.modules.regioncountry.service.RegionCountryService;
import java.util.List;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class RegionCountryServiceImpl implements RegionCountryService {

    private final RegionCountryMapper regionCountryMapper;

    public RegionCountryServiceImpl(RegionCountryMapper regionCountryMapper) {
        this.regionCountryMapper = regionCountryMapper;
    }

    @Override
    public List<RegionCountryResponse> listCountries() {
        return regionCountryMapper.findAllCountries().stream()
                .map(entity -> {
                    RegionCountryResponse response = new RegionCountryResponse();
                    BeanUtils.copyProperties(entity, response);
                    return response;
                })
                .toList();
    }
}
