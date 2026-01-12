package com.example.englishservice.domain.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class AuthInfoResponse {
    private Long userId;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String profileUrl;
    private String role;
    private List<String> authorities;
}
