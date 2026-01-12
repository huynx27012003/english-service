package com.example.englishservice.domain.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Request to create a custom topic with vocab list")
public class CustomTopicRequest {
    @Schema(description = "Topic name", example = "My Custom Topic")
    private String name;

    @Schema(description = "Child ID that owns this custom topic", example = "1")
    private Long childId;

    @Schema(description = "List of vocab items (word and meaning only)")
    private List<VocabItem> vocabList;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    @Schema(description = "Vocab item for request")
    public static class VocabItem {
        @Schema(example = "apple")
        private String word;
        @Schema(example = "quả táo")
        private String meaning;
    }
}
