package com.example.app.modules.regioncountry.mapper;

import com.example.app.modules.regioncountry.domain.RegionCountryEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RegionCountryMapper {

    List<RegionCountryEntity> findAllCountries();
}
