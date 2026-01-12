package com.example.englishservice.service;

import com.example.englishservice.config.OpenAiApiProperties;
import com.example.englishservice.domain.openai.OpenAiChatRequest;
import com.example.englishservice.domain.openai.OpenAiChatResponse;
import com.example.englishservice.domain.openai.OpenAiMessage;
import com.example.englishservice.domain.response.GeneratedVocab;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {
    private final OpenAiApiProperties properties;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();

    public List<GeneratedVocab> generateVocab(String query) {
        String baseUrl = Optional.ofNullable(properties.getUrl()).orElse("https://api.openai.com/v1");
        String apiKey = properties.getKey();
        if (apiKey == null || apiKey.isBlank()) {
             apiKey = System.getenv("OPENAI_API_KEY");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OpenAI API key is not configured. Set openai.api.key or env OPENAI_API_KEY");
        }

        String url = baseUrl.endsWith("/") ? baseUrl + "chat/completions" : baseUrl + "/chat/completions";
        String prompt = buildPrompt(query);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        OpenAiChatRequest requestBody = OpenAiChatRequest.builder()
                .model(Optional.ofNullable(properties.getModel()).orElse("gpt-4o-mini"))
                .messages(List.of(OpenAiMessage.builder().role("user").content(prompt).build()))
                .build();

        HttpEntity<OpenAiChatRequest> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<OpenAiChatResponse> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, OpenAiChatResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null &&
                    response.getBody().getChoices() != null && !response.getBody().getChoices().isEmpty()) {

                String content = response.getBody().getChoices().get(0).getMessage().getContent();
                return parseVocabList(content);
            }
        } catch (Exception e) {
            log.error("Error generating vocab from OpenAI", e);
            throw new RuntimeException("Failed to generate vocab from OpenAI", e);
        }

        return Collections.emptyList();
    }

    private String buildPrompt(String query) {
        return "Hãy tạo danh sách 20 từ vựng tiếng Anh thân quen với trẻ em tiểu học và cấp 2, liên quan đến: '" + query + "'. " +
                "Trả về DUY NHẤT JSON hợp lệ là một mảng các object. " +
                "Mỗi object gồm: " +
                "{\"word\": <từ tiếng Anh>, \"meaning\": <nghĩa tiếng Việt>}. " +
                "KHÔNG thêm giải thích, KHÔNG thêm văn bản ngoài JSON.";
    }


    private List<GeneratedVocab> parseVocabList(String content) {
        List<GeneratedVocab> list = new java.util.ArrayList<>();
        try {
            list = objectMapper.readValue(content, new TypeReference<List<GeneratedVocab>>() {});
        } catch (Exception e) {
            int start = content.indexOf('[');
            int end = content.lastIndexOf(']');
            if (start >= 0 && end > start) {
                String slice = content.substring(start, end + 1);
                try {
                    list = objectMapper.readValue(slice, new TypeReference<List<GeneratedVocab>>() {});
                } catch (Exception ignored) {}
            }
        }
        
        return list != null ? list : Collections.emptyList();
    }
}
