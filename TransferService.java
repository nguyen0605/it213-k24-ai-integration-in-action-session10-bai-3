package com.example.promptregistry.service;

import io.langfuse.Langfuse;
import io.langfuse.client.resources.prompts.sdk.Prompt;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TransferService {

    private final Langfuse langfuse;
    private final ChatClient chatClient;

    @Autowired
    public TransferService(Langfuse langfuse, ChatClient chatClient) {
        this.langfuse = langfuse;
        this.chatClient = chatClient;
    }

    public String processTransfer(String senderName, double currentBalance, String userInput) {
        try {
            // 1. Lấy Dynamic Prompt từ Langfuse Registry
            Prompt langfusePrompt = langfuse.getPrompt("transfer_prompt");

            // 2. Chuẩn bị tham số động
            Map<String, Object> variables = new HashMap<>();
            variables.put("sender_name", senderName);
            variables.put("current_balance", String.format("%.0f", currentBalance));
            variables.put("user_input", userInput);

            // 3. Compile prompt với các biến động được lấy từ Langfuse
            String promptTemplateString = langfusePrompt.getPrompt();
            PromptTemplate template = new PromptTemplate(promptTemplateString);
            org.springframework.ai.chat.prompt.Prompt springPrompt = template.create(variables);

            // 4. Thực thi gọi LLM thông qua ChatClient của Spring AI
            String response = chatClient.call(springPrompt).getResult().getOutput().getContent();

            return response;
        } catch (Exception e) {
            // Cơ chế dự phòng (Fallback) khi dịch vụ Langfuse gặp sự cố
            return getFallbackResponse(senderName, currentBalance, userInput);
        }
    }

    private String getFallbackResponse(String senderName, double currentBalance, String userInput) {
        return "{\"status\": \"FAILED\", \"error\": \"SYSTEM_ERROR\", \"message\": \"Hệ thống gặp sự cố tạm thời, vui lòng thử lại sau.\"}";
    }
}