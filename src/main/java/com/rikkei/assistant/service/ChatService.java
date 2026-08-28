package com.rikkei.assistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private static final String SYSTEM = """
            Bạn là Rikkei Internal AI Assistant — trợ lý nội bộ công ty Rikkeisoft.
            1. Dùng RAG (context tài liệu) khi hỏi chính sách, nội quy, phúc lợi.
            2. Dùng Tool khi hỏi nhân viên, phòng ban, đơn nghỉ phép.
            3. Có thể kết hợp RAG + Tool.
            4. Không bịa thông tin. Nếu không có dữ liệu, trả lời:
               "Xin lỗi, tôi không tìm thấy thông tin này trong tài liệu nội bộ."
            5. Trả lời tiếng Việt, rõ ràng.
            """;

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public ChatService(ChatClient chatClient, VectorStore vectorStore) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
    }

    public Map<String, Object> chat(String message) {
        var docs = vectorStore.similaritySearch(
                SearchRequest.builder().query(message).topK(4).build());

        String answer = chatClient.prompt()
                .system(SYSTEM)
                .user(message)
                .advisors(QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(SearchRequest.builder().topK(4).build())
                        .build())
                .call()
                .content();

        List<Map<String, Object>> sources = docs == null ? List.of() : docs.stream()
                .map(d -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("document", d.getMetadata().getOrDefault("source", "unknown"));
                    m.put("score", d.getMetadata().getOrDefault("distance", "n/a"));
                    String text = d.getText();
                    m.put("snippet", text == null ? "" : (text.length() <= 120 ? text : text.substring(0, 120) + "..."));
                    return m;
                })
                .collect(Collectors.toList());

        return Map.of("answer", answer != null ? answer : "", "sources", sources);
    }
}
