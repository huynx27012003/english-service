package com.example.englishservice.domain.request;

import lombok.Data;

@Data
public class ClerkLoginRequest {
    private String email;
    private String fullName;
    private String avatarUrl;
    private String token;
}


