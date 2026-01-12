package com.example.englishservice.domain.openai;

import lombok.Data;

import java.util.List;

@Data
public class OpenAiChatResponse {
    private List<Choice> choices;

    @Data
    public static class Choice {
        private OpenAiMessage message;
    }
}

