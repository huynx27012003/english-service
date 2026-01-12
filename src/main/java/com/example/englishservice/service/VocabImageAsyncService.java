package com.example.englishservice.service;

import com.example.englishservice.domain.model.Vocab;
import com.example.englishservice.repository.VocabRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VocabImageAsyncService {

    private final CloudinaryService cloudinaryService;
    private final VocabRepo vocabRepo;

    @Async
    public void uploadImagesAsync(Long topicId, List<Vocab> vocabs) {
        for (Vocab vocab : vocabs) {
            if (vocab == null) continue;
            uploadWithRetry(topicId, vocab);
        }
    }

    private void uploadWithRetry(Long topicId, Vocab vocab) {
        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                String encodedWord = URLEncoder.encode(vocab.getWord(), StandardCharsets.UTF_8);
                String imageUrl = "https://image.pollinations.ai/prompt/" + encodedWord + "%20cartoon%20illustration";

                var result = cloudinaryService.uploadTopicVocabImageFromUrl(
                        topicId,
                        vocab.getWord(),
                        imageUrl
                );
                vocabRepo.updateUrlById(vocab.getMrid(), result.secureUrl());
                return;
            } catch (RuntimeException ex) {
                if (isPollinationsUnavailable(ex)) {
                    log.info("Pollinations.ai failed for word={}, skipping Cloudinary update", vocab.getWord());
                    return;
                }
                log.warn("Upload image failed [word={}, attempt={}]", vocab.getWord(), attempt, ex);
                if (attempt < maxRetries) {
                    sleepSilently(500);
                }
            }
        }
    }

    private boolean isPollinationsUnavailable(RuntimeException ex) {
        String msg = ex.getMessage();
        return msg != null && msg.contains("pollinations.ai");
    }

    private void sleepSilently(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
        }
    }
}
