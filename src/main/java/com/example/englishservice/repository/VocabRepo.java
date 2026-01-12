package com.example.englishservice.repository;

import com.example.englishservice.domain.model.Vocab;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VocabRepo extends JpaRepository<Vocab, Long> {
    List<Vocab> findByTopicIdOrderByMridAsc(Long topicId);

    @Modifying
    @Transactional
    @Query("update Vocab v set v.url = :url where v.mrid = :id")
    void updateUrlById(Long id, String url);
}

