package com.example.englishservice.service;

import com.example.englishservice.config.CloudinaryProperties;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final CloudinaryProperties properties;

    private void validateFile(MultipartFile file) {
        if (file==null && file.isEmpty()) {
            throw new IllegalArgumentException("file is empty");
        }
    }

    private boolean hasCredentials() {
        return !(properties.getCloudName().isBlank())
                && !(properties.getApiKey().isBlank())
                && !(properties.getApiSecret().isBlank());
    }
    private void validateCredentials() {
        if (!hasCredentials()) {
            throw new IllegalArgumentException("Cloudinary credentials are not configured");
        }
    }

    private Cloudinary buildClient() {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", properties.getCloudName(),
                "api_key", properties.getApiKey(),
                "api_secret", properties.getApiSecret()
        ));
    }
    public void deleteImage(String publicId) {
        if (publicId == null || publicId.isBlank()) {
            return;
        }
        String cloudName = properties.getCloudName();
        String apiKey = properties.getApiKey();
        String apiSecret = properties.getApiSecret();

        if (cloudName == null || apiKey == null || apiSecret == null
                || cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            return;
        }

        try {
            Cloudinary client = buildClient();
            client.uploader().destroy(publicId, ObjectUtils.emptyMap());
        } catch (Exception ex) {
        }
    }

    public CloudinaryUploadResult uploadChildAvatar(Long childId, MultipartFile file) {

        validateFile(file);
        validateCredentials();
        String publicId = "child_" + childId;
        try {
            Cloudinary client = buildClient();
            byte[] bytes = file.getBytes();

            Map<?, ?> uploadResult = client.uploader().upload(bytes, ObjectUtils.asMap(
                    "folder", "child_profile",
                    "public_id", publicId,
                    "overwrite", true
            ));
            String secureUrl = (String) uploadResult.get("secure_url");
            String returnedPublicId = (String) uploadResult.get("public_id");
            if (secureUrl == null || returnedPublicId == null) {
                throw new RuntimeException("Invalid Cloudinary upload response");
            }
            return new CloudinaryUploadResult(secureUrl, returnedPublicId);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file bytes", e);
        } catch (Exception ex) {
            throw new RuntimeException("Error calling Cloudinary upload: " + ex.getMessage(), ex);
        }
    }
    public CloudinaryUploadResult uploadParentAvatar(Long parentId, MultipartFile file) {

        validateFile(file);
        validateCredentials();

        String publicId = "user_" + parentId;

        try {
            Cloudinary client = buildClient();
            byte[] bytes = file.getBytes();

            Map<?, ?> uploadResult = client.uploader().upload(bytes, ObjectUtils.asMap(
                    "folder", "user_profile",
                    "public_id", publicId,
                    "overwrite", true
            ));

            String secureUrl = (String) uploadResult.get("secure_url");
            String returnedPublicId = (String) uploadResult.get("public_id");
            if (secureUrl == null || returnedPublicId == null) {
                throw new RuntimeException("Invalid Cloudinary upload response");
            }
            return new CloudinaryUploadResult(secureUrl, returnedPublicId);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file bytes", e);
        } catch (Exception ex) {
            throw new RuntimeException("Error calling Cloudinary upload: " + ex.getMessage(), ex);
        }
    }

    public CloudinaryUploadResult uploadTopicVocabImage(Long topicId, String word, MultipartFile file) {

        validateFile(file);

        String cloudName = properties.getCloudName();
        String apiKey = properties.getApiKey();
        String apiSecret = properties.getApiSecret();

        if (cloudName == null || apiKey == null || apiSecret == null
                || cloudName.isBlank() || apiKey.isBlank() || apiSecret.isBlank()) {
            throw new IllegalStateException("Cloudinary credentials are not configured");
        }

        String base = (word == null || word.isBlank())
                ? "vocab"
                : word.toLowerCase().replaceAll("[^a-z0-9]+", "_");
        String publicId = "topic_" + topicId + "_" + base;

        try {
            Cloudinary client = buildClient();
            byte[] bytes = file.getBytes();

            Map<?, ?> uploadResult = client.uploader().upload(bytes, ObjectUtils.asMap(
                    "folder", "topic_vocab",
                    "public_id", publicId,
                    "overwrite", true
            ));

            String secureUrl = (String) uploadResult.get("secure_url");
            String returnedPublicId = (String) uploadResult.get("public_id");
            if (secureUrl == null || returnedPublicId == null) {
                throw new RuntimeException("Invalid Cloudinary upload response");
            }
            return new CloudinaryUploadResult(secureUrl, returnedPublicId);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file bytes", e);
        } catch (Exception ex) {
            throw new RuntimeException("Error calling Cloudinary upload: " + ex.getMessage(), ex);
        }
    }

    public CloudinaryUploadResult uploadTopicVocabImageFromUrl(Long topicId, String word, String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new IllegalArgumentException("Image URL is empty");
        }

        validateCredentials();
        String base = (word == null || word.isBlank())
                ? "vocab"
                : word.toLowerCase().replaceAll("[^a-z0-9]+", "_");
        String publicId = "topic_" + topicId + "_" + base;
        try {
            Cloudinary client = buildClient();
            
            Map<?, ?> uploadResult = client.uploader().upload(imageUrl, ObjectUtils.asMap(
                    "folder", "topic_vocab",
                    "public_id", publicId,
                    "overwrite", true
            ));

            String secureUrl = (String) uploadResult.get("secure_url");
            String returnedPublicId = (String) uploadResult.get("public_id");
            if (secureUrl == null || returnedPublicId == null) {
                throw new RuntimeException("Invalid Cloudinary upload response");
            }
            return new CloudinaryUploadResult(secureUrl, returnedPublicId);
        } catch (Exception ex) {
            throw new RuntimeException("Error calling Cloudinary upload from URL: " + ex.getMessage(), ex);
        }
    }

    public record CloudinaryUploadResult(String secureUrl, String publicId) {}
}
