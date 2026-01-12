package com.example.englishservice.service;

import com.example.englishservice.domain.response.VocabResponse;
import com.example.englishservice.domain.response.VocabDetailResponse;
import com.example.englishservice.domain.model.ChildVocab;
import com.example.englishservice.domain.model.Vocab;
import com.example.englishservice.repository.ChildVocabRepo;
import com.example.englishservice.repository.VocabRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VocabService {
    private final VocabRepo vocabRepo;
    private final ChildVocabRepo childVocabRepo;

    public List<VocabResponse> getVocabsByTopicAndChild(Long topicId, Long childId) {
        List<Vocab> vocabs = vocabRepo.findByTopicIdOrderByMridAsc(topicId);
        Set<Long> completedVocabIds = childVocabRepo.getByChildId(childId)
                .stream()
                .map(ChildVocab::getVocabId)
                .collect(Collectors.toSet());

        return vocabs.stream()
                .map(vocab -> new VocabResponse(
                        vocab.getMrid(),
                        vocab.getWord(),
                        vocab.getMeaning(),
                        vocab.getUrl(),
                        vocab.getType(),
                        completedVocabIds.contains(vocab.getMrid())
                ))
                .collect(Collectors.toList());
    }
    public void deleteCustomVocab(Long vocabId) {
        Vocab vocab = vocabRepo.findById(vocabId)
                .orElseThrow(() -> new RuntimeException("Vocab not found"));
        if (!"custom".equalsIgnoreCase(vocab.getType())) {
            throw new RuntimeException("Only custom vocabs can be deleted");
        }
        vocabRepo.delete(vocab);
    }

    public VocabDetailResponse getVocabDetail(Long vocabId) {
        Vocab vocab = vocabRepo.findById(vocabId)
                .orElseThrow(() -> new RuntimeException("Vocab not found"));
        return VocabDetailResponse.builder()
                .mrid(vocab.getMrid())
                .word(vocab.getWord())
                .meaning(vocab.getMeaning())
                .url(vocab.getUrl())
                .topicId(vocab.getTopicId())
                .type(vocab.getType())
                .soundUrl(vocab.getSoundUrl())
                .build();
    }

    public void updateVocabSoundUrl(Long vocabId, String soundUrl) {
        Vocab vocab = vocabRepo.findById(vocabId)
                .orElseThrow(() -> new RuntimeException("Vocab not found"));
        vocab.setSoundUrl(soundUrl);
        vocabRepo.save(vocab);
    }
}
