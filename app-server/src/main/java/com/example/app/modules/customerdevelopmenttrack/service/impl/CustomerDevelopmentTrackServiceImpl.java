package com.example.app.modules.customerdevelopmenttrack.service.impl;

import com.example.app.common.security.CurrentUserService;
import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.customerdevelopmenttrack.domain.CustomerDevelopmentTrackEntity;
import com.example.app.modules.customerdevelopmenttrack.dto.CreateCustomerDevelopmentTrackRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackQueryRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackResponse;
import com.example.app.modules.customerdevelopmenttrack.dto.CustomerDevelopmentTrackUpsertRequest;
import com.example.app.modules.customerdevelopmenttrack.dto.UpdateCustomerDevelopmentTrackRequest;
import com.example.app.modules.customerdevelopmenttrack.mapper.CustomerDevelopmentTrackMapper;
import com.example.app.modules.customerdevelopmenttrack.service.CustomerDevelopmentTrackService;
import com.example.app.modules.userdatapermission.service.UserDataPermissionService;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class CustomerDevelopmentTrackServiceImpl implements CustomerDevelopmentTrackService {

    private static final String MASTER_TABLE_NAME = "客户开发跟踪记录表";

    private final CustomerDevelopmentTrackMapper customerDevelopmentTrackMapper;
    private final UserDataPermissionService userDataPermissionService;
    private final CurrentUserService currentUserService;

    public CustomerDevelopmentTrackServiceImpl(CustomerDevelopmentTrackMapper customerDevelopmentTrackMapper,
                                               UserDataPermissionService userDataPermissionService,
                                               CurrentUserService currentUserService) {
        this.customerDevelopmentTrackMapper = customerDevelopmentTrackMapper;
        this.userDataPermissionService = userDataPermissionService;
        this.currentUserService = currentUserService;
    }

    @Override
    public PageResponse<CustomerDevelopmentTrackResponse> list(CustomerDevelopmentTrackQueryRequest query) {
        String currentUserName = currentUserService.getCurrentUserName();
        Set<String> viewableOwners = userDataPermissionService.getViewableOwners(currentUserName, MASTER_TABLE_NAME);
        if (viewableOwners.isEmpty()) {
            return new PageResponse<>(List.of(), 0, query.getPageNum(), query.getPageSize());
        }
        query.setViewableOwnerNames(viewableOwners);

        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = customerDevelopmentTrackMapper.count(query);
        List<CustomerDevelopmentTrackResponse> list = customerDevelopmentTrackMapper
                .findPage(query, offset, query.getPageSize())
                .stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public CustomerDevelopmentTrackResponse getById(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        CustomerDevelopmentTrackEntity entity = requireById(id);
        ensureCanView(currentUserName, entity);
        return toResponse(entity);
    }

    @Override
    public CustomerDevelopmentTrackResponse create(CreateCustomerDevelopmentTrackRequest request) {
        String currentUserName = currentUserService.getCurrentUserName();
        fillDefaultOwner(request, currentUserName);
        ensureCanEdit(currentUserName, request.getSalespersonName());
        ensureUniqueCustomerId(request.getCustomerId(), null);

        CustomerDevelopmentTrackEntity entity = toEntity(request);
        customerDevelopmentTrackMapper.insert(entity);
        return getById(entity.getId());
    }

    @Override
    public CustomerDevelopmentTrackResponse update(Integer id, UpdateCustomerDevelopmentTrackRequest request) {
        String currentUserName = currentUserService.getCurrentUserName();
        CustomerDevelopmentTrackEntity existing = requireById(id);
        ensureCanEdit(currentUserName, existing.getSalespersonName());

        CustomerDevelopmentTrackEntity entity = toEntity(request);
        String targetCustomerId = StringUtils.hasText(request.getCustomerId())
                ? request.getCustomerId()
                : existing.getCustomerId();
        String targetSalespersonName = StringUtils.hasText(request.getSalespersonName())
                ? request.getSalespersonName()
                : existing.getSalespersonName();

        ensureUniqueCustomerId(targetCustomerId, id);
        ensureCanEdit(currentUserName, targetSalespersonName);

        entity.setCustomerId(targetCustomerId);
        entity.setSalespersonName(targetSalespersonName);
        mergeForUpdate(existing, entity);
        customerDevelopmentTrackMapper.updateById(id, entity);
        return getById(id);
    }

    @Override
    public void delete(Integer id) {
        String currentUserName = currentUserService.getCurrentUserName();
        CustomerDevelopmentTrackEntity existing = requireById(id);
        ensureCanEdit(currentUserName, existing.getSalespersonName());
        customerDevelopmentTrackMapper.deleteById(id);
    }

    private void ensureUniqueCustomerId(String customerId, Integer currentId) {
        CustomerDevelopmentTrackEntity duplicate = customerDevelopmentTrackMapper.findByCustomerId(customerId);
        if (duplicate != null && !Objects.equals(duplicate.getId(), currentId)) {
            throw new BusinessException(HttpStatus.CONFLICT, "客户ID已存在: " + customerId);
        }
    }

    private CustomerDevelopmentTrackEntity requireById(Integer id) {
        CustomerDevelopmentTrackEntity entity = customerDevelopmentTrackMapper.findById(id);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "客户开发跟踪记录不存在: " + id);
        }
        return entity;
    }

    private void fillDefaultOwner(CustomerDevelopmentTrackUpsertRequest request, String currentUserName) {
        if (!StringUtils.hasText(request.getSalespersonName())) {
            request.setSalespersonName(currentUserName);
        }
    }

    private void ensureCanView(String currentUserName, CustomerDevelopmentTrackEntity entity) {
        if (!userDataPermissionService.canView(currentUserName, MASTER_TABLE_NAME, entity.getSalespersonName())) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "无权查看该业务员的数据: " + entity.getSalespersonName());
        }
    }

    private void ensureCanEdit(String currentUserName, String ownerName) {
        if (!StringUtils.hasText(ownerName)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "业务员名称不能为空");
        }
        if (!userDataPermissionService.canEdit(currentUserName, MASTER_TABLE_NAME, ownerName)) {
            throw new BusinessException(
                    HttpStatus.FORBIDDEN,
                    "无权编辑该业务员的数据: " + ownerName);
        }
    }

    private CustomerDevelopmentTrackEntity toEntity(CustomerDevelopmentTrackUpsertRequest request) {
        CustomerDevelopmentTrackEntity entity = new CustomerDevelopmentTrackEntity();
        entity.setCustomerId(request.getCustomerId());
        entity.setCustomerShortName(request.getCustomerShortName());
        entity.setCustomerName(request.getCustomerName());
        entity.setCustomerCountry(request.getCustomerCountry());
        entity.setRecordDate(request.getRecordDate());
        entity.setCustomerAddress(request.getCustomerAddress());
        entity.setSalesperson(request.getSalesperson());
        entity.setCustomerSource(request.getCustomerSource());
        entity.setCustomerContact(request.getCustomerContact());
        entity.setCustomerPhone(request.getCustomerPhone());
        entity.setWechatOrEmail(request.getWechatOrEmail());
        entity.setSalesScale(request.getSalesScale());
        entity.setSalesPlatform(request.getSalesPlatform());
        entity.setCustomerStatus(request.getCustomerStatus());
        entity.setIntendedProduct(request.getIntendedProduct());
        entity.setFirstVisitTime(request.getFirstVisitTime());
        entity.setFirstContactDescription(request.getFirstContactDescription());
        entity.setQuotationStatus(request.getQuotationStatus());
        entity.setSampleStatus(request.getSampleStatus());
        entity.setSecondFollowUpRecord(request.getSecondFollowUpRecord());
        entity.setSecondFollowUpTime(request.getSecondFollowUpTime());
        entity.setThirdFollowUpRecord(request.getThirdFollowUpRecord());
        entity.setThirdFollowUpTime(request.getThirdFollowUpTime());
        entity.setDealDifficulty(request.getDealDifficulty());
        entity.setTrackingRemark(request.getTrackingRemark());
        entity.setPrinted(request.getPrinted());
        entity.setSubmitted(request.getSubmitted());
        entity.setApprovalStatus(request.getApprovalStatus());
        entity.setDepartmentName(request.getDepartmentName());
        entity.setSalespersonName(request.getSalespersonName());
        entity.setCompleted(request.getCompleted());
        return entity;
    }

    private void mergeForUpdate(CustomerDevelopmentTrackEntity existing, CustomerDevelopmentTrackEntity target) {
        if (target.getCustomerShortName() == null) { target.setCustomerShortName(existing.getCustomerShortName()); }
        if (target.getCustomerName() == null) { target.setCustomerName(existing.getCustomerName()); }
        if (target.getCustomerCountry() == null) { target.setCustomerCountry(existing.getCustomerCountry()); }
        if (target.getRecordDate() == null) { target.setRecordDate(existing.getRecordDate()); }
        if (target.getCustomerAddress() == null) { target.setCustomerAddress(existing.getCustomerAddress()); }
        if (target.getSalesperson() == null) { target.setSalesperson(existing.getSalesperson()); }
        if (target.getCustomerSource() == null) { target.setCustomerSource(existing.getCustomerSource()); }
        if (target.getCustomerContact() == null) { target.setCustomerContact(existing.getCustomerContact()); }
        if (target.getCustomerPhone() == null) { target.setCustomerPhone(existing.getCustomerPhone()); }
        if (target.getWechatOrEmail() == null) { target.setWechatOrEmail(existing.getWechatOrEmail()); }
        if (target.getSalesScale() == null) { target.setSalesScale(existing.getSalesScale()); }
        if (target.getSalesPlatform() == null) { target.setSalesPlatform(existing.getSalesPlatform()); }
        if (target.getCustomerStatus() == null) { target.setCustomerStatus(existing.getCustomerStatus()); }
        if (target.getIntendedProduct() == null) { target.setIntendedProduct(existing.getIntendedProduct()); }
        if (target.getFirstVisitTime() == null) { target.setFirstVisitTime(existing.getFirstVisitTime()); }
        if (target.getFirstContactDescription() == null) { target.setFirstContactDescription(existing.getFirstContactDescription()); }
        if (target.getQuotationStatus() == null) { target.setQuotationStatus(existing.getQuotationStatus()); }
        if (target.getSampleStatus() == null) { target.setSampleStatus(existing.getSampleStatus()); }
        if (target.getSecondFollowUpRecord() == null) { target.setSecondFollowUpRecord(existing.getSecondFollowUpRecord()); }
        if (target.getSecondFollowUpTime() == null) { target.setSecondFollowUpTime(existing.getSecondFollowUpTime()); }
        if (target.getThirdFollowUpRecord() == null) { target.setThirdFollowUpRecord(existing.getThirdFollowUpRecord()); }
        if (target.getThirdFollowUpTime() == null) { target.setThirdFollowUpTime(existing.getThirdFollowUpTime()); }
        if (target.getDealDifficulty() == null) { target.setDealDifficulty(existing.getDealDifficulty()); }
        if (target.getTrackingRemark() == null) { target.setTrackingRemark(existing.getTrackingRemark()); }
        if (target.getPrinted() == null) { target.setPrinted(existing.getPrinted()); }
        if (target.getSubmitted() == null) { target.setSubmitted(existing.getSubmitted()); }
        if (target.getApprovalStatus() == null) { target.setApprovalStatus(existing.getApprovalStatus()); }
        if (target.getDepartmentName() == null) { target.setDepartmentName(existing.getDepartmentName()); }
        if (target.getSalespersonName() == null) { target.setSalespersonName(existing.getSalespersonName()); }
        if (target.getCompleted() == null) { target.setCompleted(existing.getCompleted()); }
    }

    private CustomerDevelopmentTrackResponse toResponse(CustomerDevelopmentTrackEntity entity) {
        CustomerDevelopmentTrackResponse response = new CustomerDevelopmentTrackResponse();
        response.setId(entity.getId());
        response.setCustomerId(entity.getCustomerId());
        response.setCustomerShortName(entity.getCustomerShortName());
        response.setCustomerName(entity.getCustomerName());
        response.setCustomerCountry(entity.getCustomerCountry());
        response.setRecordDate(entity.getRecordDate());
        response.setCustomerAddress(entity.getCustomerAddress());
        response.setSalesperson(entity.getSalesperson());
        response.setCustomerSource(entity.getCustomerSource());
        response.setCustomerContact(entity.getCustomerContact());
        response.setCustomerPhone(entity.getCustomerPhone());
        response.setWechatOrEmail(entity.getWechatOrEmail());
        response.setSalesScale(entity.getSalesScale());
        response.setSalesPlatform(entity.getSalesPlatform());
        response.setCustomerStatus(entity.getCustomerStatus());
        response.setIntendedProduct(entity.getIntendedProduct());
        response.setFirstVisitTime(entity.getFirstVisitTime());
        response.setFirstContactDescription(entity.getFirstContactDescription());
        response.setQuotationStatus(entity.getQuotationStatus());
        response.setSampleStatus(entity.getSampleStatus());
        response.setSecondFollowUpRecord(entity.getSecondFollowUpRecord());
        response.setSecondFollowUpTime(entity.getSecondFollowUpTime());
        response.setThirdFollowUpRecord(entity.getThirdFollowUpRecord());
        response.setThirdFollowUpTime(entity.getThirdFollowUpTime());
        response.setDealDifficulty(entity.getDealDifficulty());
        response.setTrackingRemark(entity.getTrackingRemark());
        response.setPrinted(entity.getPrinted());
        response.setSubmitted(entity.getSubmitted());
        response.setApprovalStatus(entity.getApprovalStatus());
        response.setDepartmentName(entity.getDepartmentName());
        response.setSalespersonName(entity.getSalespersonName());
        response.setCompleted(entity.getCompleted());
        return response;
    }
}
