package com.example.englishservice.service;

import com.example.englishservice.config.OpenAiApiProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sound.sampled.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OpenAiAudioService {

    private final OpenAiApiProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String TRANSCRIBE_MODEL = "gpt-4o-mini-transcribe";
    private static final String TTS_MODEL = "gpt-4o-mini-tts";
    private static final String TTS_VOICE = "alloy";

    private String resolveBaseUrl() {
        return Optional.ofNullable(properties.getUrl())
                .filter(s -> !s.isBlank())
                .orElse("https://api.openai.com/v1");
    }

    private String resolveApiKey() {
        String apiKey = properties.getKey();
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getenv("OPENAI_API_KEY");
        }
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("OpenAI API key is not configured. Set openai.api.key or env OPENAI_API_KEY");
        }
        return apiKey;
    }

    // public TranscriptionResult transcribeAudio(MultipartFile audioFile) {
    //     if (audioFile == null || audioFile.isEmpty()) {
    //         throw new IllegalArgumentException("Audio file is empty");
    //     }

    //     String baseUrl = resolveBaseUrl();
    //     String apiKey = resolveApiKey();
    //     String url = baseUrl.endsWith("/") ? baseUrl + "audio/transcriptions" : baseUrl + "/audio/transcriptions";

    //     HttpHeaders headers = new HttpHeaders();
    //     headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    //     headers.setBearerAuth(apiKey);

    //     MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

    //     try {
    //         ByteArrayResource fileResource = new ByteArrayResource(audioFile.getBytes()) {
    //             @Override
    //             public String getFilename() {
    //                 return audioFile.getOriginalFilename() != null
    //                         ? audioFile.getOriginalFilename()
    //                         : "audio.m4a";
    //             }
    //         };

    //         body.add("file", fileResource);
    //         body.add("model", "whisper-1");
    //         body.add("response_format", "verbose_json");
    //     } catch (IOException e) {
    //         throw new RuntimeException("Failed to read audio file bytes", e);
    //     }

    //     HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

    //     try {
    //         ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);
            
    //         if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
    //             throw new RuntimeException("Empty response from OpenAI transcription");
    //         }
            
    //         Map<String, Object> bodyMap = response.getBody();
    //         String text = (String) bodyMap.get("text");
    //         Double duration = null;
    //         Object durationObj = bodyMap.get("duration");
    //         if (durationObj instanceof Number) {
    //             duration = ((Number) durationObj).doubleValue();
    //         } else if (durationObj instanceof String) {
    //             try {
    //                  duration = Double.parseDouble((String) durationObj);
    //             } catch(Exception e){}
    //         }
            
    //         return new TranscriptionResult(text, duration);
    //     } catch (Exception e) {
    //         throw new RuntimeException("Failed to transcribe audio: " + e.getMessage(), e);
    //     }
    // }

    public record TranscriptionResult(String text, Double durationSeconds) {}
public TranscriptionResult transcribeAudio(MultipartFile audioFile) throws IOException {
    if (audioFile == null || audioFile.isEmpty()) {
        throw new IllegalArgumentException("Audio file is empty");
    }

    String url = resolveBaseUrl() + "/audio/transcriptions";

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);
    headers.setBearerAuth(resolveApiKey());

    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", new ByteArrayResource(audioFile.getBytes()) {
        @Override
        public String getFilename() {
            return audioFile.getOriginalFilename();
        }
    });
    body.add("model", "whisper-1");
    body.add("response_format", "verbose_json");

    ResponseEntity<Map> response =
            restTemplate.postForEntity(url, new HttpEntity<>(body, headers), Map.class);

    Map<String, Object> result = response.getBody();
    String text = (String) result.get("text");
    Double duration = result.get("duration") != null
            ? Double.valueOf(result.get("duration").toString())
            : null;

    return new TranscriptionResult(text, duration);
}


    public byte[] textToSpeech(String text) {
        String baseUrl = resolveBaseUrl();
        String apiKey = resolveApiKey();
        String url = baseUrl.endsWith("/") ? baseUrl + "audio/speech" : baseUrl + "/audio/speech";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(List.of(MediaType.APPLICATION_OCTET_STREAM));
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", TTS_MODEL);
        body.put("voice", TTS_VOICE);
        body.put("input", text);
        body.put("response_format", "wav");

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                byte[].class
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new RuntimeException("Empty response from OpenAI speech");
        }

        return response.getBody();
    }
}

