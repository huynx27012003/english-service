package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChildProgressResponse {
    private Long topicId;
    private String topicName;
    private String topicType;
    private Integer wordCompletedCount;
    private Integer toltalVocab;
    private Double progressPercent;
}
