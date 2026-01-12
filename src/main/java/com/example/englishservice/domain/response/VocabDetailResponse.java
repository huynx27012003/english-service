package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocabDetailResponse {
    private Long mrid;
    private String word;
    private String meaning;
    private String url;
    private Long topicId;
    private String type;
    private String soundUrl;
}

