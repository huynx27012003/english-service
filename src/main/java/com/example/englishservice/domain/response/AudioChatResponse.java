package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AudioChatResponse {

    private String userText;
    private String replyText;
    private String audioBase64;
}

