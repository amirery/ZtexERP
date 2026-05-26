package com.example.app.modules.messagecenter.controller;

import com.example.app.common.web.ApiResponse;
import com.example.app.modules.messagecenter.service.MessageCenterService;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/message-centers")
public class MessageCenterController {

    private final MessageCenterService messageCenterService;

    public MessageCenterController(MessageCenterService messageCenterService) {
        this.messageCenterService = messageCenterService;
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        return ApiResponse.ok(messageCenterService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Map<String, Object>> update(@PathVariable("id") Integer id,
                                                   @RequestBody Map<String, Object> request) {
        return ApiResponse.ok(messageCenterService.update(id, request));
    }
}
