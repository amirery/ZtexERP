package com.example.app.modules.department.service.impl;

import com.example.app.common.web.BusinessException;
import com.example.app.common.web.PageResponse;
import com.example.app.modules.department.domain.DepartmentEntity;
import com.example.app.modules.department.dto.CreateDepartmentRequest;
import com.example.app.modules.department.dto.DepartmentQueryRequest;
import com.example.app.modules.department.dto.DepartmentResponse;
import com.example.app.modules.department.dto.DepartmentUpsertRequest;
import com.example.app.modules.department.dto.UpdateDepartmentRequest;
import com.example.app.modules.department.mapper.DepartmentMapper;
import com.example.app.modules.department.service.DepartmentService;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentMapper departmentMapper;

    public DepartmentServiceImpl(DepartmentMapper departmentMapper) {
        this.departmentMapper = departmentMapper;
    }

    @Override
    public PageResponse<DepartmentResponse> list(DepartmentQueryRequest query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        long total = departmentMapper.count(query);
        List<DepartmentResponse> list = departmentMapper.findPage(query, offset, query.getPageSize()).stream()
                .map(this::toResponse)
                .toList();
        return new PageResponse<>(list, total, query.getPageNum(), query.getPageSize());
    }

    @Override
    public DepartmentResponse getByCode(String departmentCode) {
        return toResponse(requireByCode(departmentCode));
    }

    @Override
    public DepartmentResponse create(CreateDepartmentRequest request) {
        if (departmentMapper.findByCode(request.getDepartmentCode()) != null) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Department code already exists: " + request.getDepartmentCode());
        }
        if (departmentMapper.findByName(request.getDepartmentName()) != null) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Department name already exists: " + request.getDepartmentName());
        }
        DepartmentEntity entity = toEntity(request);
        departmentMapper.insert(entity);
        return getByCode(entity.getDepartmentCode());
    }

    @Override
    public DepartmentResponse update(String oldDepartmentCode, UpdateDepartmentRequest request) {
        DepartmentEntity existing = requireByCode(oldDepartmentCode);
        String targetDepartmentCode = StringUtils.hasText(request.getDepartmentCode())
                ? request.getDepartmentCode()
                : oldDepartmentCode;
        String targetDepartmentName = StringUtils.hasText(request.getDepartmentName())
                ? request.getDepartmentName()
                : existing.getDepartmentName();

        if (!Objects.equals(oldDepartmentCode, targetDepartmentCode)
                && departmentMapper.findByCode(targetDepartmentCode) != null) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Department code already exists: " + targetDepartmentCode);
        }
        if (!Objects.equals(existing.getDepartmentName(), targetDepartmentName)
                && departmentMapper.findByName(targetDepartmentName) != null) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "Department name already exists: " + targetDepartmentName);
        }

        DepartmentEntity entity = toEntity(request);
        entity.setDepartmentCode(targetDepartmentCode);
        entity.setDepartmentName(targetDepartmentName);
        mergeForUpdate(existing, entity);
        departmentMapper.updateByCode(oldDepartmentCode, entity);
        return getByCode(targetDepartmentCode);
    }

    @Override
    public void delete(String departmentCode) {
        requireByCode(departmentCode);
        departmentMapper.deleteByCode(departmentCode);
    }

    private DepartmentEntity requireByCode(String departmentCode) {
        DepartmentEntity entity = departmentMapper.findByCode(departmentCode);
        if (entity == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "Department not found: " + departmentCode);
        }
        return entity;
    }

    private DepartmentEntity toEntity(DepartmentUpsertRequest request) {
        DepartmentEntity entity = new DepartmentEntity();
        entity.setDepartmentCode(request.getDepartmentCode());
        entity.setDepartmentName(request.getDepartmentName());
        entity.setEnglishName(request.getEnglishName());
        entity.setChineseAddress(request.getChineseAddress());
        entity.setEnglishAddress(request.getEnglishAddress());
        entity.setManager(request.getManager());
        return entity;
    }

    private void mergeForUpdate(DepartmentEntity existing, DepartmentEntity target) {
        if (target.getEnglishName() == null) { target.setEnglishName(existing.getEnglishName()); }
        if (target.getChineseAddress() == null) { target.setChineseAddress(existing.getChineseAddress()); }
        if (target.getEnglishAddress() == null) { target.setEnglishAddress(existing.getEnglishAddress()); }
        if (target.getManager() == null) { target.setManager(existing.getManager()); }
    }

    private DepartmentResponse toResponse(DepartmentEntity entity) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(entity.getId());
        response.setDepartmentCode(entity.getDepartmentCode());
        response.setDepartmentName(entity.getDepartmentName());
        response.setEnglishName(entity.getEnglishName());
        response.setChineseAddress(entity.getChineseAddress());
        response.setEnglishAddress(entity.getEnglishAddress());
        response.setManager(entity.getManager());
        return response;
    }
}
