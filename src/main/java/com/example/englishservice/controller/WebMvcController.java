package com.example.englishservice.controller;

import com.example.englishservice.domain.model.ChildSession;
import com.example.englishservice.domain.model.Parent;
import com.example.englishservice.repository.ChildSessionRepo;
import com.example.englishservice.repository.ParentRepo;
import com.example.englishservice.repository.TopicRepo;
import com.example.englishservice.repository.VocabRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class WebMvcController {

    private final ParentRepo parentRepo;
    private final TopicRepo topicRepo;
    private final VocabRepo vocabRepo;
    private final ChildSessionRepo childSessionRepo;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/home")
    public String home(Authentication authentication, Model model, 
                       @RequestParam(required = false, defaultValue = "7days") String userRange,
                       @RequestParam(required = false, defaultValue = "1year") String sessionRange) {
        if (authentication != null) {
            model.addAttribute("username", authentication.getName());
            model.addAttribute("authorities", authentication.getAuthorities());
        }

        long totalParents = parentRepo.count();
        long totalVocabs = vocabRepo.count();
        long totalTopics = topicRepo.count();
        long totalSecondsSum = childSessionRepo.findAll().stream()
                .mapToLong(s -> s.getDurationSeconds() != null ? s.getDurationSeconds() : 0L)
                .sum();
        long totalMinutes = totalSecondsSum / 60;

        model.addAttribute("pageTitle", "Home");
        model.addAttribute("totalParents", totalParents);
        model.addAttribute("totalVocabs", totalVocabs);
        model.addAttribute("totalTopics", totalTopics);
        model.addAttribute("totalMinutes", totalMinutes);
        model.addAttribute("userTimeRange", userRange);
        model.addAttribute("sessionTimeRange", sessionRange);

        List<String> userChartLabels = new ArrayList<>();
        List<Long> userChartData = new ArrayList<>();
        DateTimeFormatter dayFormatter = DateTimeFormatter.ofPattern("dd/MM");
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MM/yyyy");
        LocalDate today = LocalDate.now();

        if ("1year".equals(userRange)) {
            YearMonth currentMonth = YearMonth.from(today);
            YearMonth startMonth = currentMonth.minusMonths(11);
            Map<YearMonth, Long> usersByMonth = new LinkedHashMap<>();
            YearMonth cursor = startMonth;
            while (!cursor.isAfter(currentMonth)) {
                usersByMonth.put(cursor, 0L);
                cursor = cursor.plusMonths(1);
            }

            for (Parent parent : parentRepo.findAll()) {
                if (parent.getCreatedDate() != null) {
                    YearMonth createdYm = YearMonth.from(parent.getCreatedDate().toLocalDate());
                    if (!createdYm.isBefore(startMonth) && !createdYm.isAfter(currentMonth)) {
                        usersByMonth.computeIfPresent(createdYm, (k, v) -> v + 1);
                    }
                }
            }

            usersByMonth.forEach((ym, count) -> {
                userChartLabels.add(monthFormatter.format(ym.atDay(1)));
                userChartData.add(count);
            });
        } else {
            int daysBack = "1month".equals(userRange) ? 29 : 6;
            LocalDate startDate = today.minusDays(daysBack);
            Map<LocalDate, Long> usersByDay = new LinkedHashMap<>();
            for (int i = daysBack; i >= 0; i--) {
                LocalDate d = today.minusDays(i);
                usersByDay.put(d, 0L);
            }

            for (Parent parent : parentRepo.findAll()) {
                if (parent.getCreatedDate() != null) {
                    LocalDate created = parent.getCreatedDate().toLocalDate();
                    if (!created.isBefore(startDate) && !created.isAfter(today)) {
                        usersByDay.computeIfPresent(created, (k, v) -> v + 1);
                    }
                }
            }

            usersByDay.forEach((date, count) -> {
                userChartLabels.add(dayFormatter.format(date));
                userChartData.add(count);
            });
        }
        model.addAttribute("userChartLabels", userChartLabels);
        model.addAttribute("userChartData", userChartData);

        List<String> sessionMonthLabels = new ArrayList<>();
        List<Double> sessionMonthHours = new ArrayList<>();

        if ("1year".equals(sessionRange)) {
            YearMonth currentYm = YearMonth.from(today);
            YearMonth firstYm = currentYm.minusMonths(11);
            Map<YearMonth, Long> secondsByMonth = new LinkedHashMap<>();
            YearMonth cursor = firstYm;
            while (!cursor.isAfter(currentYm)) {
                secondsByMonth.put(cursor, 0L);
                cursor = cursor.plusMonths(1);
            }

            for (ChildSession session : childSessionRepo.findAll()) {
                if (session.getStartTime() == null) continue;
                YearMonth ym = YearMonth.from(session.getStartTime());
                if (!ym.isBefore(firstYm) && !ym.isAfter(currentYm)) {
                    long ds = getDuration(session);
                    secondsByMonth.computeIfPresent(ym, (k, v) -> v + ds);
                }
            }

            secondsByMonth.forEach((ym, secs) -> {
                sessionMonthLabels.add(monthFormatter.format(ym.atDay(1)));
                sessionMonthHours.add(Math.round(secs / 3600.0 * 10.0) / 10.0);
            });
        } else {
            int daysBack = "1month".equals(sessionRange) ? 29 : 6;
            LocalDate startDate = today.minusDays(daysBack);
            Map<LocalDate, Long> secondsByDay = new LinkedHashMap<>();
            for (int i = daysBack; i >= 0; i--) {
                secondsByDay.put(today.minusDays(i), 0L);
            }

            for (ChildSession session : childSessionRepo.findAll()) {
                if (session.getStartTime() == null) continue;
                LocalDate d = session.getStartTime().toLocalDate();
                if (!d.isBefore(startDate) && !d.isAfter(today)) {
                    long ds = getDuration(session);
                    secondsByDay.computeIfPresent(d, (k, v) -> v + ds);
                }
            }

            secondsByDay.forEach((date, secs) -> {
                sessionMonthLabels.add(dayFormatter.format(date));
                sessionMonthHours.add(Math.round(secs / 3600.0 * 10.0) / 10.0);
            });
        }

        model.addAttribute("sessionMonthLabels", sessionMonthLabels);
        model.addAttribute("sessionMonthHours", sessionMonthHours);

        return "home";
    }

    private long getDuration(ChildSession session) {
        long ds = 0;
        if (session.getDurationSeconds() != null) {
            ds = session.getDurationSeconds();
        } else if (session.getStartTime() != null && session.getEndTime() != null) {
            ds = java.time.Duration.between(session.getStartTime(), session.getEndTime()).getSeconds();
        }
        return Math.max(0, ds);
    }
}
