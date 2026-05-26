package com.example.app.modules.messagecenter.service;

import java.util.Map;

public interface MessageCenterService {

    Map<String, Object> create(Map<String, Object> request);

    Map<String, Object> update(Integer id, Map<String, Object> request);
}
