package com.example.englishservice.domain.response;
import lombok.*;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChildResponse {
    private Long mrid;
    private String fullName;
    private String profileUrl;
    private String cloudinaryPublicId;
    private Integer candyNumber;
    private java.time.LocalDateTime createdDate;
}
