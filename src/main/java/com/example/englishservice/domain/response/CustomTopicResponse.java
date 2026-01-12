package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class CustomTopicResponse {
    private Long topicId;
    private String name;
    private String type;
    private List<VocabItem> vocabs;

    @Data
    @AllArgsConstructor
    public static class VocabItem {
        private Long id;
        private String word;
        private String meaning;
        private String type;
        private String imageUrl;
    }
}

