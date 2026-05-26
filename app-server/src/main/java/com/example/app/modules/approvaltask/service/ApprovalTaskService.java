package com.example.app.modules.approvaltask.service;

import java.util.Map;

public interface ApprovalTaskService {

    Map<String, Object> findByDocument(String documentName, String documentNo);

    Map<String, Object> create(Map<String, Object> request);

    Map<String, Object> update(String taskId, Map<String, Object> request);
}
