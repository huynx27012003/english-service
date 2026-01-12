package com.example.englishservice.repository;

import com.example.englishservice.domain.model.ChildSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ChildSessionRepo extends JpaRepository<ChildSession, Long> {

    List<ChildSession> findByChildId(Long childId);

    List<ChildSession> findByChildIdAndStartTimeBetween(Long childId, LocalDateTime from, LocalDateTime to);

    Optional<ChildSession> findFirstByChildIdAndEndTimeIsNullOrderByStartTimeDesc(Long childId);
}

