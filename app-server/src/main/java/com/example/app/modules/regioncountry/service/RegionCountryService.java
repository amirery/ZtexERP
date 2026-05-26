package com.example.app.modules.regioncountry.service;

import com.example.app.modules.regioncountry.dto.RegionCountryResponse;
import java.util.List;

public interface RegionCountryService {

    List<RegionCountryResponse> listCountries();
}
