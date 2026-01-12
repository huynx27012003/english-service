package com.example.englishservice.service;

import com.example.englishservice.domain.chat.ChatHistoryItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatConversationService {

    private final ChatHistoryService chatHistoryService;
    private final OpenAiChatService openAiChatService;

    public String chat(Long userId, String userMessage) {
        if (userId == null) {
            return openAiChatService.chatWithHistory(null, userMessage, null);
        }
        List<ChatHistoryItem> history = chatHistoryService.getHistory(userId);
        String reply = openAiChatService.chatWithHistory(userId, userMessage, history);
        ChatHistoryItem userItem = ChatHistoryItem.builder()
                .role("user")
                .content(userMessage)
                .build();
        chatHistoryService.appendMessage(userId, userItem);

        ChatHistoryItem assistantItem = ChatHistoryItem.builder()
                .role("assistant")
                .content(reply)
                .build();
        chatHistoryService.appendMessage(userId, assistantItem);

        return reply;
    }
}
