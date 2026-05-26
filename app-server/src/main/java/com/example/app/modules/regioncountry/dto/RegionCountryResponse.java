package com.example.app.modules.regioncountry.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RegionCountryResponse {

    @JsonProperty("ID")
    private Integer id;

    @JsonProperty("编码")
    private String code;

    @JsonProperty("英文名")
    private String englishName;

    @JsonProperty("其他")
    private String otherName;

    @JsonProperty("类型")
    private String type;

    @JsonProperty("IsChina")
    private String isChina;

    @JsonProperty("IsCity")
    private String isCity;

    @JsonProperty("Sel")
    private String selected;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getEnglishName() { return englishName; }
    public void setEnglishName(String englishName) { this.englishName = englishName; }
    public String getOtherName() { return otherName; }
    public void setOtherName(String otherName) { this.otherName = otherName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getIsChina() { return isChina; }
    public void setIsChina(String isChina) { this.isChina = isChina; }
    public String getIsCity() { return isCity; }
    public void setIsCity(String isCity) { this.isCity = isCity; }
    public String getSelected() { return selected; }
    public void setSelected(String selected) { this.selected = selected; }
}
