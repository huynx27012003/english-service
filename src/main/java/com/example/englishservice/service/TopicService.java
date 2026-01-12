package com.example.englishservice.service;

import com.example.englishservice.domain.response.CustomTopicResponse;
import com.example.englishservice.domain.model.Topic;
import com.example.englishservice.domain.model.Vocab;
import com.example.englishservice.domain.request.CustomTopicRequest;
import com.example.englishservice.repository.ChildRepo;
import com.example.englishservice.repository.TopicRepo;
import com.example.englishservice.repository.VocabRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TopicService {
    private final TopicRepo topicRepo;
    private final VocabRepo vocabRepo;
    private final VocabImageAsyncService vocabImageAsyncService;
    private final ChildRepo childRepo;

    public List<Topic> getAllTopics() {
        return topicRepo.findAllByOrderByMridAsc();
    }

    @Transactional
    public void deleteTopic(Long topicId, Long parentId) {
        Topic topic = topicRepo.findById(topicId)
                .orElseThrow(() -> new IllegalArgumentException("Topic not found"));
        if (!"custom".equalsIgnoreCase(topic.getType())) {
            throw new IllegalArgumentException("Only custom topic can be deleted");
        }
        if (topic.getChildId() == null) {
            throw new IllegalArgumentException("Topic not found");
        }
        boolean ownedByParent = childRepo.findById(topic.getChildId())
                .map(child -> parentId != null && parentId.equals(child.getParentId()))
                .orElse(false);
        if (!ownedByParent) {
            throw new IllegalArgumentException("Topic not found");
        }

        List<Vocab> vocabs = vocabRepo.findByTopicIdOrderByMridAsc(topicId);
        if (!vocabs.isEmpty()) {
            vocabRepo.deleteAll(vocabs);
        }
        topicRepo.delete(topic);
    }

    /*

    public CustomTopicResponse createCustomTopic(CustomTopicRequest request) {
        if (request == null || request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Topic name is required");
        }

        Topic topic = saveNewTopic(request);
        List<Vocab> toSave = (request.getVocabList() == null ? List.<CustomTopicRequest.VocabItem>of() : request.getVocabList())
                .stream()
                .filter(it -> it != null && it.getWord() != null && !it.getWord().trim().isEmpty() && it.getMeaning() != null && !it.getMeaning().trim().isEmpty())
                .map(it -> {
                    Vocab v = new Vocab();
                    v.setWord(it.getWord().trim());
                    v.setMeaning(it.getMeaning().trim());
                    v.setTopicId(topic.getMrid());
                    v.setType("custom");
                    v.setUrl(""); // Default empty
                    return v;
                })
                .collect(Collectors.toList());

        toSave.parallelStream().forEach(v -> {
            int maxRetries = 3;
            for (int attempt = 1; attempt <= maxRetries; attempt++) {
                try {
                    String encodedWord = java.net.URLEncoder.encode(v.getWord(), java.nio.charset.StandardCharsets.UTF_8);
                    String tempImageUrl = "https://image.pollinations.ai/prompt/" + encodedWord + "%20cartoon%20illustration";

                    var uploadResult = cloudinaryService.uploadTopicVocabImageFromUrl(
                            topic.getMrid(),
                            v.getWord(),
                            tempImageUrl
                    );
                    v.setUrl(uploadResult.secureUrl());
                    break;
                } catch (Exception e) {
                    if (attempt == maxRetries) {
                        v.setUrl("");
                    } else {
                        try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                    }
                }
            }
        });

        List<Vocab> saved = saveVocabs(toSave);

        return new CustomTopicResponse(
                topic.getMrid(),
                topic.getName(),
                topic.getType(),
                saved.stream()
                        .map(v -> new CustomTopicResponse.VocabItem(v.getMrid(), v.getWord(), v.getMeaning(), v.getType(), v.getUrl()))
                        .collect(Collectors.toList())
        );
    }
    */

    @Transactional
    public CustomTopicResponse createCustomTopic(CustomTopicRequest request) {
        validateRequest(request);
        Topic topic = saveNewTopic(request);
        List<Vocab> vocabs = buildVocabs(request, topic);
        List<Vocab> savedVocabs = saveVocabs(vocabs);

        vocabImageAsyncService.uploadImagesAsync(topic.getMrid(), savedVocabs);
        return mapResponse(topic, savedVocabs);
    }

    private void validateRequest(CustomTopicRequest request) {
        if (request == null || request.getName() == null || request.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Topic name is required");
        }
    }

    protected Topic saveNewTopic(CustomTopicRequest request) {
        Topic topic = new Topic();
        topic.setName(request.getName().trim());
        topic.setType("custom");
        topic.setChildId(request.getChildId());
        topic.setUrl("");
        return topicRepo.save(topic);
    }

    protected List<Vocab> buildVocabs(CustomTopicRequest request, Topic topic) {
        if (request.getVocabList() == null) {
            return Collections.emptyList();
        }

//        return request.getVocabList().stream()
//                .filter(it ->
//                        it != null &&
//                                it.getWord() != null && !it.getWord().trim().isEmpty() &&
//                                it.getMeaning() != null && !it.getMeaning().trim().isEmpty()
//                )
//                .map(it -> {
//                    Vocab v = new Vocab();
//                    v.setWord(it.getWord().trim());
//                    v.setMeaning(it.getMeaning().trim());
//                    v.setTopicId(topic.getMrid());
//                    v.setType("custom");
//                    v.setUrl("");
//                    return v;
//                })
//                .collect(Collectors.toList());
        return request.getVocabList().stream()
                .filter(it ->
                        it != null &&
                                it.getWord() != null && !it.getWord().trim().isEmpty() &&
                                it.getMeaning() != null && !it.getMeaning().trim().isEmpty()
                )
                .map(it -> Vocab.builder()
                        .word(it.getWord().trim())
                        .meaning(it.getMeaning().trim())
                        .topicId(topic.getMrid())
                        .type("custom")
                        .url("")
                        .build()
                )
                .collect(Collectors.toList());

    }

    protected List<Vocab> saveVocabs(List<Vocab> vocabs) {
        if (vocabs.isEmpty()) {
            return Collections.emptyList();
        }
        return vocabRepo.saveAll(vocabs);
    }

    private CustomTopicResponse mapResponse(Topic topic, List<Vocab> vocabs) {
        return new CustomTopicResponse(
                topic.getMrid(),
                topic.getName(),
                topic.getType(),
                vocabs.stream()
                        .map(v -> new CustomTopicResponse.VocabItem(
                                v.getMrid(),
                                v.getWord(),
                                v.getMeaning(),
                                v.getType(),
                                v.getUrl()
                        ))
                        .collect(Collectors.toList())
        );
    }
}
