package com.example.englishservice.repository;

import com.example.englishservice.domain.model.ChildVocab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ChildVocabRepo extends JpaRepository<ChildVocab, Long> {
    List<ChildVocab> getByChildId(Long childId);
    boolean existsByChildIdAndVocabId(Long childId, Long vocabId);
}
