package com.example.app.modules.approvaltask.service.impl;

import com.example.app.common.web.BusinessException;
import com.example.app.modules.approvaltask.mapper.ApprovalTaskMapper;
import com.example.app.modules.approvaltask.service.ApprovalTaskService;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TimeZone;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ApprovalTaskServiceImpl implements ApprovalTaskService {

    private static final String[] DATE_TIME_FIELDS = {"申请日期", "更新时间", "签审日期"};
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private final ApprovalTaskMapper approvalTaskMapper;

    public ApprovalTaskServiceImpl(ApprovalTaskMapper approvalTaskMapper) {
        this.approvalTaskMapper = approvalTaskMapper;
    }

    @Override
    public Map<String, Object> findByDocument(String documentName, String documentNo) {
        if (!StringUtils.hasText(documentName)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "单据名称不能为空");
        }
        if (!StringUtils.hasText(documentNo)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "单据号码不能为空");
        }
        return formatResponse(approvalTaskMapper.findByDocument(documentName.trim(), documentNo.trim()));
    }

    @Override
    @Transactional
    public Map<String, Object> create(Map<String, Object> request) {
        Map<String, Object> entity = normalize(request, true);
        String taskId = getText(entity.get("任务ID"));
        if (!StringUtils.hasText(taskId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "任务ID不能为空");
        }
        approvalTaskMapper.insert(entity);
        return formatResponse(approvalTaskMapper.findByDocument(
                getText(entity.get("单据名称")),
                getText(entity.get("单据号码"))
        ));
    }

    @Override
    @Transactional
    public Map<String, Object> update(String taskId, Map<String, Object> request) {
        if (!StringUtils.hasText(taskId)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "任务ID不能为空");
        }
        Map<String, Object> entity = normalize(request, false);
        int updated = approvalTaskMapper.updateByTaskId(taskId, entity);
        if (updated == 0) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "签审任务不存在: " + taskId);
        }
        return formatResponse(approvalTaskMapper.findByDocument(
                getText(entity.get("单据名称")),
                getText(entity.get("单据号码"))
        ));
    }

    private Map<String, Object> normalize(Map<String, Object> request, boolean keepTaskId) {
        Map<String, Object> entity = new LinkedHashMap<>();
        if (request != null) {
            entity.putAll(request);
        }
        entity.remove("ID");
        if (!keepTaskId) {
            entity.remove("任务ID");
        }
        return entity;
    }

    private String getText(Object value) {
        return value == null ? null : String.valueOf(value).trim();
    }

    private Map<String, Object> formatResponse(Map<String, Object> source) {
        if (source == null) {
            return null;
        }
        Map<String, Object> result = new LinkedHashMap<>(source);
        for (String fieldName : DATE_TIME_FIELDS) {
            Object value = result.get(fieldName);
            if (value instanceof Timestamp timestamp) {
                result.put(fieldName, formatTimestamp(timestamp));
            }
        }
        return result;
    }

    private String formatTimestamp(Timestamp timestamp) {
        SimpleDateFormat formatter = new SimpleDateFormat(DATE_TIME_PATTERN);
        formatter.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
        return formatter.format(timestamp);
    }
}
