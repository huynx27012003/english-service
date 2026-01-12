package com.example.englishservice.controller;

import com.example.englishservice.domain.response.GeneratedVocab;
import com.example.englishservice.domain.response.AudioChatResponse;
import com.example.englishservice.service.ChatService;
import com.example.englishservice.service.ChatConversationService;
import com.example.englishservice.service.ChatDailyLimitService;
import com.example.englishservice.service.ChatHistoryService;
import com.example.englishservice.service.OpenAiAudioService;
import com.example.englishservice.common.utils.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Base64;

import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR;

@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController extends CommonController {
    private final ChatService chatService;
    private final ChatConversationService chatConversationService;
    private final ChatDailyLimitService chatDailyLimitService;
    private final ChatHistoryService chatHistoryService;
    private final OpenAiAudioService openAiAudioService;

    @Operation(
            summary = "Generate 20 English words for a topic",
            description = "Return JSON array of {word, meaning} for a given topic string",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Generated vocab list",
                            content = @Content(mediaType = "application/json",
                                    array = @ArraySchema(schema = @Schema(implementation = GeneratedVocab.class))))
            }
    )
    @GetMapping
    public ResponseEntity<?> generate(@RequestParam("message") String query) {
        List<GeneratedVocab> result = chatService.generateVocab(query);
        return toSuccessResult(result, "Generate vocab success");
    }

    @Operation(
            summary = "Chatbot conversation using OpenAI with Redis history",
            description = "Gửi câu hỏi tự do, backend sẽ lưu lịch sử hội thoại (đã tóm tắt) trong Redis theo userId, và dùng lịch sử này cho lần trả lời tiếp theo.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Chatbot reply",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = String.class)))
            }
    )
    @PostMapping
    public ResponseEntity<?> chat(@RequestParam("message") String message) {
        Long userId = SecurityUtils.getCurrentUserId();
        String reply = chatConversationService.chat(userId, message);
        return toSuccessResult(reply, "Chat success");
    }
    @Operation(
            summary = "Chatbot conversation via audio (OpenAI STT + TTS)",
            description = "Nhận file âm thanh, dùng OpenAI STT để lấy text, chat với lịch sử (Redis) và trả về text + file âm thanh TTS (mp3, base64).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Audio chatbot reply",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AudioChatResponse.class)))
            }
    )
    @PostMapping(value = "/audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> chatAudio(@RequestPart("audio") MultipartFile audioFile) {
        Long userId = SecurityUtils.getCurrentUserId();
        if (audioFile == null || audioFile.isEmpty()) {
            return toExceptionResult("Audio file is required", com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND);
        }
        if (userId != null) {
            long currentCount = chatDailyLimitService.incrementAndGet(userId);
            if (chatDailyLimitService.isOverLimit(currentCount)) {
                return toExceptionResult("You have used your 2 speaking turns for today. Let's practice again tomorrow!",
                        RETURN_CODE_ERROR);
            }
        }
        try {
            var transcribeResult = openAiAudioService.transcribeAudio(audioFile);
            String userText = transcribeResult.text();
            Double duration = transcribeResult.durationSeconds();
            String chatInput = userText;


            if (duration != null && duration > 0) {
                int wordCount = userText == null ? 0 : userText.trim().split("\\s+").length;
                double minutes = duration / 60.0;
                int wpm = (int) Math.round(wordCount / minutes);
                String speedStatus = "Normal";
                if (wpm < 100) speedStatus = "Slow";
                else if (wpm > 130) speedStatus = "Fast";
                else speedStatus = "Fluent";
                chatInput += String.format(
                    "\n\n(System Info: User's speech rate is approx %d words/minute. Reference fluent range: 100-130 wpm. Status: %s. Please include a brief comment on their fluency in your response.)", 
                    wpm, speedStatus
                );
            }
            String replyText = chatConversationService.chat(userId, chatInput);


            byte[] audioBytes = openAiAudioService.textToSpeech(replyText);
            String audioBase64 = Base64.getEncoder().encodeToString(audioBytes);
            AudioChatResponse payload = AudioChatResponse.builder()
                    .userText(userText)
                    .replyText(replyText)
                    .audioBase64(audioBase64)
                    .build();

            return toSuccessResult(payload, "Chat audio success");
        } catch (Exception ex) {
            log.error("Error processing audio chat", ex);
            return toExceptionResult("Failed to process audio chat", com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND);
        }
    }

    @Operation(
            summary = "Clear chat history for current user",
            description = "Xóa toàn bộ lịch sử hội thoại đang lưu trong Redis cho user hiện tại.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "History cleared")
            }
    )
    @PostMapping("/clear-history")
    public ResponseEntity<?> clearHistory() {
        Long userId = SecurityUtils.getCurrentUserId();
        chatHistoryService.clearHistory(userId);
        return toSuccessResultNull();
    }
}
