package com.example.app.modules.user.dto;

import java.util.List;

public class UserMetadataResponse {

    private List<UserOptionResponse> departments;
    private List<UserOptionResponse> companies;
    private List<UserOptionResponse> factories;
    private List<UserOptionResponse> genders;
    private List<UserOptionResponse> duties;
    private List<UserOptionResponse> adminOptions;
    private List<UserOptionResponse> userTypes;
    private List<UserOptionResponse> leaders;
    private List<UserOptionResponse> statuses;
    private List<UserOptionResponse> positions;

    public List<UserOptionResponse> getDepartments() {
        return departments;
    }

    public void setDepartments(List<UserOptionResponse> departments) {
        this.departments = departments;
    }

    public List<UserOptionResponse> getCompanies() {
        return companies;
    }

    public void setCompanies(List<UserOptionResponse> companies) {
        this.companies = companies;
    }

    public List<UserOptionResponse> getFactories() {
        return factories;
    }

    public void setFactories(List<UserOptionResponse> factories) {
        this.factories = factories;
    }

    public List<UserOptionResponse> getGenders() {
        return genders;
    }

    public void setGenders(List<UserOptionResponse> genders) {
        this.genders = genders;
    }

    public List<UserOptionResponse> getDuties() {
        return duties;
    }

    public void setDuties(List<UserOptionResponse> duties) {
        this.duties = duties;
    }

    public List<UserOptionResponse> getAdminOptions() {
        return adminOptions;
    }

    public void setAdminOptions(List<UserOptionResponse> adminOptions) {
        this.adminOptions = adminOptions;
    }

    public List<UserOptionResponse> getUserTypes() {
        return userTypes;
    }

    public void setUserTypes(List<UserOptionResponse> userTypes) {
        this.userTypes = userTypes;
    }

    public List<UserOptionResponse> getLeaders() {
        return leaders;
    }

    public void setLeaders(List<UserOptionResponse> leaders) {
        this.leaders = leaders;
    }

    public List<UserOptionResponse> getStatuses() {
        return statuses;
    }

    public void setStatuses(List<UserOptionResponse> statuses) {
        this.statuses = statuses;
    }

    public List<UserOptionResponse> getPositions() {
        return positions;
    }

    public void setPositions(List<UserOptionResponse> positions) {
        this.positions = positions;
    }
}
