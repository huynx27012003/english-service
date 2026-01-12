package com.example.englishservice.repository;

import com.example.englishservice.domain.model.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TopicRepo extends JpaRepository<Topic, Long> {
    List<Topic> findAllByOrderByMridAsc();

    List<Topic> findByTypeIgnoreCaseOrderByMridAsc(String type);

    List<Topic> findByChildIdIsNullOrderByMridAsc();

    @Query(
            value = """
                    SELECT
                        t.mrid AS topic_id,
                        t.name AS topic_name,
                        t.type AS topic_type,        
                        COUNT(DISTINCT v.mrid) AS total_vocab,
                        COUNT(DISTINCT CASE WHEN cv.child_id = :childId THEN v.mrid END) AS word_completed
                    FROM topic t
                    LEFT JOIN vocab v ON v.topic_id = t.mrid
                    LEFT JOIN child_vocab cv ON cv.vocab_id = v.mrid AND cv.child_id = :childId
                    WHERE t.child_id IS NULL OR t.child_id = :childId
                    GROUP BY t.mrid, t.name, t.type
                    ORDER BY t.mrid
                    """,
            nativeQuery = true)
    List<ChildTopicProgressProjection> findTopicProgressByChild(@Param("childId") Long childId);
}
