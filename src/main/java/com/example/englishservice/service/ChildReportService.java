package com.example.englishservice.service;

import com.example.englishservice.domain.model.Child;
import com.example.englishservice.domain.model.ChildSession;
import com.example.englishservice.domain.model.ChildVocab;
import com.example.englishservice.domain.response.ChildProgressResponse;
import com.example.englishservice.domain.response.ChildReportResponse;
import com.example.englishservice.repository.ChildRepo;
import com.example.englishservice.repository.ChildSessionRepo;
import com.example.englishservice.repository.ChildVocabRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChildReportService {

    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Ho_Chi_Minh");

    private final ChildRepo childRepo;
    private final ChildVocabRepo childVocabRepo;
    private final ChildSessionRepo childSessionRepo;
    private final ProgressService progressService;

    public ChildReportResponse getReport(Long childId) {
        Child child = childRepo.findById(childId)
                .orElseThrow(() -> new IllegalArgumentException("Child not found"));

        List<ChildProgressResponse> topicProgress = progressService.getTopicProgressByChild(childId);
        long topicsCompleted = topicProgress.stream()
                .filter(tp -> tp.getToltalVocab() != null && tp.getToltalVocab() > 0)
                .filter(tp -> Objects.equals(tp.getWordCompletedCount(), tp.getToltalVocab()))
                .count();

        List<ChildVocab> childVocabs = childVocabRepo.getByChildId(childId);
        long vocabCompleted = childVocabs.stream()
                .map(ChildVocab::getVocabId)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        List<ChildSession> allSessions = childSessionRepo.findByChildId(childId);
        long totalSecondsAll = allSessions.stream()
                .mapToLong(this::effectiveDurationSeconds)
                .sum();

        LocalDate today = LocalDate.now(ZONE_ID);
        LocalDate sevenDaysAgo = today.minusDays(6);
        LocalDateTime from = sevenDaysAgo.atStartOfDay();
        LocalDateTime to = today.atTime(LocalTime.MAX);

        List<ChildSession> last7Sessions =
                childSessionRepo.findByChildIdAndStartTimeBetween(childId, from, to);

        long totalSecondsLast7 = last7Sessions.stream()
                .mapToLong(this::effectiveDurationSeconds)
                .sum();
        LocalDate joinedFromSessions = allSessions.stream()
                .map(ChildSession::getStartTime)
                .filter(Objects::nonNull)
                .min(Comparator.naturalOrder())
                .map(LocalDateTime::toLocalDate)
                .orElse(null);
        LocalDate joinedDate = joinedFromSessions;
        if (child.getCreatedDate() != null) {
            LocalDate created = child.getCreatedDate().toLocalDate();
            if (joinedDate == null || created.isBefore(joinedDate)) {
                joinedDate = created;
            }
        }
        return ChildReportResponse.builder()
                .childId(child.getMrid())
                .fullName(child.getFullName())
                .profileUrl(child.getProfileUrl())
                .joinedDate(joinedDate)
                .totalTopicsCompleted(topicsCompleted)
                .totalVocabCompleted(vocabCompleted)
                .totalMinutesAll(totalSecondsAll / 60)
                .totalMinutesLast7Days(totalSecondsLast7 / 60)
                .build();
    }
    private long effectiveDurationSeconds(ChildSession session) {
        if (session == null || session.getStartTime() == null) {
            return 0L;
        }
        if (session.getDurationSeconds() != null && session.getDurationSeconds() >= 0) {
            return session.getDurationSeconds();
        }
        if (session.getEndTime() != null) {
            long seconds = Duration.between(session.getStartTime(), session.getEndTime()).getSeconds();
            return Math.max(0L, seconds);
        }
        long seconds = Duration.between(session.getStartTime(), LocalDateTime.now(ZONE_ID)).getSeconds();
        return Math.max(0L, seconds);
    }
}

