package com.example.app.modules.messagecenter.service.impl;

import com.example.app.common.web.BusinessException;
import com.example.app.modules.messagecenter.mapper.MessageCenterMapper;
import com.example.app.modules.messagecenter.service.MessageCenterService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageCenterServiceImpl implements MessageCenterService {

    private final MessageCenterMapper messageCenterMapper;

    public MessageCenterServiceImpl(MessageCenterMapper messageCenterMapper) {
        this.messageCenterMapper = messageCenterMapper;
    }

    @Override
    @Transactional
    public Map<String, Object> create(Map<String, Object> request) {
        Map<String, Object> entity = normalize(request);
        messageCenterMapper.insert(entity);
        return messageCenterMapper.findById((Integer) entity.get("ID"));
    }

    @Override
    @Transactional
    public Map<String, Object> update(Integer id, Map<String, Object> request) {
        if (messageCenterMapper.findById(id) == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "消息不存在: " + id);
        }
        Map<String, Object> entity = normalize(request);
        messageCenterMapper.updateById(id, entity);
        return messageCenterMapper.findById(id);
    }

    private Map<String, Object> normalize(Map<String, Object> request) {
        Map<String, Object> entity = new LinkedHashMap<>();
        if (request != null) {
            entity.putAll(request);
        }
        entity.remove("ID");
        return entity;
    }
}
