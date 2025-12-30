package com.mathzy.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathzy.dto.aiquestion.ChatSendRequest;
import com.mathzy.dto.aiquestion.ChatSendResponse;
import com.mathzy.entity.mysql.ChatRecord;
import com.mathzy.repository.mysql.ChatHistoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.*;

@Service
public class ChatService {

    // 指向你的 Python RAG 服务地址 (rag_api.py)
    // 也可以写死: private final String aiUrl = "http://localhost:8000/api/ask";
    @Value("${ai.service.url:http://localhost:8000/api/ask}")
    private String aiUrl;

    private final RestTemplate restTemplate;
    private final ChatHistoryRepository repo;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatService(ChatHistoryRepository repo, RestTemplateBuilder builder) {
        this.repo = repo;
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(60)) // Python 处理可能需要几秒
                .build();
    }

    public ChatSendResponse send(ChatSendRequest req) {
        // 1. 【记录】先保存用户的问题到数据库
        ChatRecord record = new ChatRecord();
        record.setUserId(req.getUserId());
        record.setQuestion(req.getQuestion());
        record.setCreateTime(java.time.LocalDateTime.now());
        record.setStatus(0); // 0=处理中
        record = repo.save(record);

        String answer = "抱歉，AI 暂时无法回答。";
        List<ChatSendResponse.SourceItem> sourceItems = new ArrayList<>();
        List<String> rawSources = new ArrayList<>();

        try {
            // 2. 【调用】构造发给 Python 的请求参数
            // Python 期望: { "question": "..." }
            Map<String, Object> pythonPayload = new HashMap<>();
            pythonPayload.put("question", req.getQuestion());
            pythonPayload.put("top_k", 3);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(pythonPayload, headers);

            // 发送请求给 Python (localhost:8000)
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiUrl, entity, Map.class);

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                Map<String, Object> body = resp.getBody();

                // 3. 【解析】处理 Python 返回的数据
                // Python 返回: { "answer": "...", "source": ["节点A", "节点B"] }
                answer = (String) body.getOrDefault("answer", "");

                // 处理来源 (Python 返回的是 List<String>)
                Object sourceObj = body.get("source");
                if (sourceObj instanceof List) {
                    rawSources = (List<String>) sourceObj;
                    for (String srcName : rawSources) {
                        // 将简单的字符串转为 SourceItem 对象，适配前端
                        ChatSendResponse.SourceItem item = new ChatSendResponse.SourceItem();
                        item.setTitle(srcName);
                        item.setSnippet("来自知识图谱检索");
                        sourceItems.add(item);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            answer = "连接 Python 知识库服务失败: " + e.getMessage();
        }

        // 4. 【更新】将 AI 的回答更新回数据库
        record.setAiAnswer(answer);
        record.setStatus(1); // 1=完成
        try {
            // 存入来源的 JSON 字符串
            record.setSourceNodes(objectMapper.writeValueAsString(rawSources));
        } catch (Exception e) {
            record.setSourceNodes("[]");
        }
        repo.save(record);

        // 5. 【返回】给前端
        ChatSendResponse response = new ChatSendResponse();
        response.setAnswer(answer);
        response.setSources(sourceItems);

        return response;
    }
}