
package com.example.englishservice.domain.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChildVocabRequest {
    private Long vocab_id;
    private Long child_id;

    public Long getVocab_id() {
        return vocab_id;
    }
}