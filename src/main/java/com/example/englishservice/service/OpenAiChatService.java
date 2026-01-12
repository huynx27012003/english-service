package com.example.englishservice.service;

import com.example.englishservice.config.OpenAiApiProperties;
import com.example.englishservice.domain.chat.ChatHistoryItem;
import com.example.englishservice.domain.openai.OpenAiChatRequest;
import com.example.englishservice.domain.openai.OpenAiChatResponse;
import com.example.englishservice.domain.openai.OpenAiMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAiChatService {

    private final OpenAiApiProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();

    public String chatWithHistory(Long userId, String userMessage, List<ChatHistoryItem> history) {
        String apiKey=getApiKey();
        String model=getModel();
        String url=getChatUrl();

        HttpHeaders headers = buildHeaders(apiKey);
        List<OpenAiMessage> messages = buildMessages(userMessage, history);

        OpenAiChatResponse response= (OpenAiChatResponse) callOpenAi(url,headers, model,messages);

        return extractContent(response);

    }
//    {
//        "id": "chatcmpl-xxx",
//            "object": "chat.completion",
//            "created": 1710000000,
//            "model": "gpt-4o-mini",
//            "choices": [
//        {
//            "index": 0,
//                "message": {
//            "role": "assistant",
//                    "content": "Hello, how can I help you?"
//        },
//            "finish_reason": "stop"
//        }
//  ]
//    }

    private String extractContent(OpenAiChatResponse response) {
        return response.getChoices()
                .get(0)
                .getMessage()
                .getContent();
    }
// exxchange: url, http mothod, api content, response mapper
    private OpenAiChatResponse callOpenAi(String url, HttpHeaders headers, String model, List<OpenAiMessage> messages) {
        OpenAiChatRequest request = OpenAiChatRequest.builder()
                .messages(messages)
                .model(model)
                .build();
        HttpEntity<OpenAiChatRequest> entity =
                new HttpEntity<>(request, headers);
        ResponseEntity<OpenAiChatResponse> responseEntity = restTemplate.exchange(url, HttpMethod.POST, entity, OpenAiChatResponse.class);
        return responseEntity.getBody();
    }

    private List<OpenAiMessage> buildMessages(String userMessage, List<ChatHistoryItem> history) {
        List<OpenAiMessage> messages = new ArrayList<>();
        messages.add(new OpenAiMessage("system", "Answer in one short paragraph (max 60 words), like a friendly IELTS speaking teacher for kids. Give feedback on vocabulary, ideas, and fluency (if speed info is provided). Suggest better words or ideas, then ask one simple follow-up speaking question."));
        if (history != null) {
            for (ChatHistoryItem item : history) {
                messages.add(
                        new OpenAiMessage(item.getRole(), item.getContent())
                );
            }
        }
        messages.add(new OpenAiMessage("user", userMessage));
        return messages;
    }

    private HttpHeaders buildHeaders(String apiKey) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        return headers;
    }

    private String getChatUrl() {
        String baseUrl= properties.getUrl() != null
                ? properties.getUrl() : "https://api.openai.com/v1";
        return baseUrl + "/chat/completions";
    }

    private String getModel() {
        return properties.getModel() != null
                ? properties.getModel() : "gpt-4o-mini";
    }

    private String getApiKey() {
        String key= properties.getKey();
        return key;
    }

}

