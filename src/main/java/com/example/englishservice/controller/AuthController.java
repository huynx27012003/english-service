package com.example.englishservice.controller;

import com.example.englishservice.common.Constants;
import com.example.englishservice.domain.model.Parent;
import com.example.englishservice.domain.request.*;
import com.example.englishservice.domain.response.AuthInfoResponse;
import com.example.englishservice.domain.response.IntrospectResponse;
import com.example.englishservice.domain.response.LoginResponse;
import com.example.englishservice.repository.ParentRepo;
import com.example.englishservice.security.AuthUser;
import com.example.englishservice.security.ClerkTokenVerifier;
import com.example.englishservice.security.JwtTokenProvider;
import com.example.englishservice.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND;
import static com.example.englishservice.common.utils.SecurityUtils.getCurrentUserId;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController extends CommonController {

    private final ParentRepo parentRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final CloudinaryService cloudinaryService;


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Parent parent = parentRepo.findByUsername(request.getUsername());
        if (parent == null) {
            return toExceptionResult("User not found", RETURN_CODE_ERROR_NOTFOUND);
        }

        if (!passwordEncoder.matches(request.getPassword(), parent.getPassword())) {
            return toExceptionResult("Invalid credentials", RETURN_CODE_ERROR_NOTFOUND);
        }

        String token = jwtTokenProvider.generateToken(
                parent.getMrid(),
                parent.getUsername(),
                parent.getRole()
        );

        return toSuccessResult(new LoginResponse(token), "Login successful");
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()) {
            return toExceptionResult("Username and password are required", RETURN_CODE_ERROR_NOTFOUND);
        }

        if (parentRepo.existsByUsername(request.getUsername())) {
            return toExceptionResult("Username already exists", RETURN_CODE_ERROR_NOTFOUND);
        }

        Parent parent = Parent.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .phone(request.getPhone())
                .fullName(request.getFullName())
                .profileUrl(request.getProfileUrl())
                .role("user")
                .build();

        parentRepo.save(parent);
        return toSuccessResult(null, "Register successful");
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return toExceptionResult("Unauthenticated", RETURN_CODE_ERROR_NOTFOUND);
        }

        AuthUser au = (AuthUser) authentication.getPrincipal();
        Parent parent = parentRepo.findById(au.getId()).orElse(null);

        AuthInfoResponse dto = new AuthInfoResponse(
                au.getId(),
                au.getUsername(),
                parent != null ? parent.getFullName() : null,
                parent != null ? parent.getEmail() : null,
                parent != null ? parent.getPhone() : null,
                parent != null ? parent.getProfileUrl() : null,
                au.getRole(),
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );

        return toSuccessResult(dto, "Authenticated user");
    }

    @PostMapping("/introspect")
    public ResponseEntity<?> introspect(@RequestBody IntrospectRequest request) {
        boolean valid = request.getToken() != null
                && jwtTokenProvider.validateToken(request.getToken());
        return toSuccessResult(new IntrospectResponse(valid), "Introspection result");
    }

    private final ClerkTokenVerifier clerkTokenVerifier;

    @PostMapping("/clerk-login")
    public ResponseEntity<?> clerkLogin(@RequestBody ClerkLoginRequest request) {
        if (request.getToken() == null || request.getToken().isBlank()) {
           return toExceptionResult("Token is required", RETURN_CODE_ERROR_NOTFOUND);
        }
        String email;
        try {
            var decodedJWT = clerkTokenVerifier.verify(request.getToken());
        } catch (Exception e) {
            log.error("Clerk token verification failed", e);
            return toExceptionResult("Invalid token", Constants.API_RESPONSE.RETURN_CODE_ERROR);
        }

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return toExceptionResult("Email is required", RETURN_CODE_ERROR_NOTFOUND);
        }

        Parent parent = parentRepo.findByEmail(request.getEmail());
        if (parent == null){
            parent = Parent.builder()
                    .email(request.getEmail())
                    .username(request.getEmail())
                    .role("user")
                    .password(passwordEncoder.encode("123456"))
                    .profileUrl(request.getAvatarUrl()).createdDate(LocalDateTime.now())
                    .build();
            parentRepo.save(parent);
        } else {
            boolean changed = false;
            if (request.getFullName() != null
                    && !request.getFullName().equals(parent.getFullName())) {
                parent.setFullName(request.getFullName());
                changed = true;
            }
            if (changed) parentRepo.save(parent);
        }

        String token = jwtTokenProvider.generateToken(
                parent.getMrid(),
                parent.getUsername(),
                parent.getRole()
        );

        return toSuccessResult(new LoginResponse(token), "Clerk login successful");
    }

    @PostMapping(value = "/upload-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadAvatar(@RequestPart("file") MultipartFile file) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        CloudinaryService.CloudinaryUploadResult result =
                cloudinaryService.uploadParentAvatar(parentId, file);

        Parent parent = parentRepo.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent not found"));

        parent.setProfileUrl(result.secureUrl());
        parentRepo.save(parent);

        return toSuccessResult(parent, "Upload avatar successful");
    }

    @PostMapping("/update-profile")
    public ResponseEntity<?> updateProfile(@RequestBody UpdateProfileRequest request) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        Parent parent = parentRepo.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent not found"));

        parent.setFullName(request.getFullName());
        parent.setEmail(request.getEmail());
        parent.setPhone(request.getPhone());

        parentRepo.save(parent);
        return toSuccessResult(parent, "Update profile successful");
    }

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        if (request == null || request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            return toExceptionResult("New password is required", RETURN_CODE_ERROR_NOTFOUND);
        }

        Parent parent = parentRepo.findById(parentId)
                .orElseThrow(() -> new IllegalArgumentException("Parent not found"));
        parent.setPassword(passwordEncoder.encode(request.getNewPassword()));
        parentRepo.save(parent);

        return toSuccessResult(null, "Change password successful");
    }
}
