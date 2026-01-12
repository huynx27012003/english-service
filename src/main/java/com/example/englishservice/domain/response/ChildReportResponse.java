package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChildReportResponse {

    private Long childId;
    private String fullName;
    private String profileUrl;

    /**
     * Ngày tham gia (dựa theo session đầu tiên), có thể null nếu chưa có buổi học nào.
     */
    private LocalDate joinedDate;

    private long totalTopicsCompleted;
    private long totalVocabCompleted;
    private long totalMinutesAll;
    private long totalMinutesLast7Days;
}

