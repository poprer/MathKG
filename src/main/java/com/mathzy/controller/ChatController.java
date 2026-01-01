package com.mathzy.controller;

import com.mathzy.dto.aiquestion.ChatSendRequest;
import com.mathzy.dto.aiquestion.ChatSendResponse;
import com.mathzy.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
//@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatService chatService;

    @Autowired
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/send")
    public ChatSendResponse sendMessage(@RequestBody ChatSendRequest request) {
        // 调用 ChatService 的 send 方法
        ChatSendResponse response = chatService.send(request);

        // 返回包含答案和来源的响应
        return response;
    }
}

