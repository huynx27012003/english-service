package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChildDetailResponse {
    private Long mrid;
    private String fullName;
    private String profileUrl;
    private String cloudinaryPublicId;
    private Integer dob;
    private Integer candyNumber;
    private java.time.LocalDateTime createdDate;
}
