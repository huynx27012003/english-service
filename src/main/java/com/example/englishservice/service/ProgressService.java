package com.example.englishservice.service;

import com.example.englishservice.domain.response.ChildProgressResponse;
import com.example.englishservice.repository.ChildTopicProgressProjection;
import com.example.englishservice.repository.TopicRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressService {
    private final TopicRepo topicRepo;

    public List<ChildProgressResponse> getTopicProgressByChild(Long childId) {
        List<ChildTopicProgressProjection> stats = topicRepo.findTopicProgressByChild(childId);
        return stats.stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ChildProgressResponse toResponse(ChildTopicProgressProjection projection) {
        int totalVocab = projection.getTotalVocab() == null ? 0 : projection.getTotalVocab();
        int wordCompleted = projection.getWordCompleted() == null ? 0 : projection.getWordCompleted();
        double progressPercent = totalVocab == 0
                ? 0.0
                : Math.round(1000.0 * wordCompleted / totalVocab) / 10.0;

        return ChildProgressResponse.builder()
                .topicId(projection.getTopicId())
                .topicName(projection.getTopicName())
                .topicType(projection.getTopicType())
                .wordCompletedCount(wordCompleted)
                .toltalVocab(totalVocab)
                .progressPercent(progressPercent)
                .build();
    }

    /*

    public List<ChildProgressResponse> getTopicProgressByChild(Long childId) {
        List<Topic> topics = topicRepo.findAllByOrderByMridAsc();
        List<ChildProgressResponse> result = new ArrayList<>();

        for (Topic topic : topics) {
            if (topic.getChildId() != null && !topic.getChildId().equals(childId)) {
                continue;
            }

            List<Vocab> vocabs = vocabRepo.findByTopicIdOrderByMridAsc(topic.getMrid());
            List<ChildVocab> completed = childVocabRepo.getByChildId(childId);

            long wordCompleted = completed.stream()
                    .filter(cv -> cv.getVocab().getTopic().getMrid().equals(topic.getMrid()))
                    .map(cv -> cv.getVocab().getMrid())
                    .distinct()
                    .count();

            int totalVocab = vocabs.size();
            double progressPercent = totalVocab == 0 ? 0.0 : Math.round(100.0 * wordCompleted / totalVocab * 10) / 10.0;

            result.add(ChildProgressResponse.builder()
                    .topicId(topic.getMrid())
                    .topicName(topic.getName())
                    .wordCompletedCount((int) wordCompleted)
                    .toltalVocab(totalVocab)
                    .progressPercent(progressPercent)
                    .build());
        }

        return result;
    }
    */
}
