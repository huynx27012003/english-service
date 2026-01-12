// src/main/java/com/example/englishservice/service/ChildVocabService.java
package com.example.englishservice.service;

import com.example.englishservice.domain.model.ChildVocab;
import com.example.englishservice.repository.ChildVocabRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChildVocabService {

    private final ChildVocabRepo childVocabRepo;

    @Transactional
    public ChildVocab createChildVocab(Long childId, Long vocabId) {
        boolean exists = childVocabRepo.existsByChildIdAndVocabId(childId, vocabId);
        if (exists) {
            return childVocabRepo.getByChildId(childId).stream()
                    .filter(cv -> vocabId.equals(cv.getVocabId()))
                    .findFirst()
                    .orElse(null);
        }

        ChildVocab childVocab = new ChildVocab();
        childVocab.setChildId(childId);
        childVocab.setVocabId(vocabId);
        return childVocabRepo.save(childVocab);
    }
}
