package com.example.app.modules.regioncountry.domain;

public class RegionCountryEntity {

    private Integer id;
    private String code;
    private String englishName;
    private String otherName;
    private String type;
    private String isChina;
    private String isCity;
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
