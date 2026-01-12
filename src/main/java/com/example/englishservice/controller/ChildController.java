package com.example.englishservice.controller;

import com.example.englishservice.domain.request.ChildRequest;
import com.example.englishservice.domain.response.ChildDetailResponse;
import com.example.englishservice.domain.model.Child;
import com.example.englishservice.service.ChildService;
import com.example.englishservice.service.ChildReportService;
import com.example.englishservice.service.CloudinaryService;
import com.example.englishservice.service.ProgressService;
import com.example.englishservice.repository.ChildRepo;
import com.example.englishservice.repository.ParentRepo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND;
import static com.example.englishservice.common.utils.SecurityUtils.getCurrentUserId;

@Slf4j
@RestController
@RequestMapping("/children")
@RequiredArgsConstructor
public class ChildController extends CommonController {
        public final ChildService childService;
        public final ProgressService progressService;
        public final ChildReportService childReportService;
        private final ParentRepo parentRepo;
        private final ChildRepo childRepo;
        private final CloudinaryService cloudinaryService;

        @Operation(summary = "Get children by parent ID", description = "Retrieve a list of children of parent", responses = {
                        @ApiResponse(responseCode = "200", description = "List of bays returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Child.class)))
        })
        @GetMapping("/get-all")
        public ResponseEntity<?> getChild() {
                Long parentId = getCurrentUserId();
                if (parentId == null || !parentRepo.existsById(parentId)) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }
                return toSuccessResult(childService.getChildrenByParentId(parentId),
                                "Get children by parent successful");
        }

        @Operation(summary = "Get List Topics with progress by child ID", description = "Retrieve a list progress of topic by childId", responses = {
                        @ApiResponse(responseCode = "200", description = "List of progress returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Child.class)))
        })
        @GetMapping("/topics")
        public ResponseEntity<?> getChildProgressByChildId(
                        @RequestParam(value = "childId") Long childId) {
                Long parentId = getCurrentUserId();
                if (parentId == null) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }
                return childRepo.findById(childId)
                                .filter(c -> parentId.equals(c.getParentId()))
                                .<ResponseEntity<?>>map(c -> toSuccessResult(
                                                progressService.getTopicProgressByChild(childId),
                                                "Get topic progress by child successful"))
                                .orElseGet(() -> toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND));
        }

        @Operation(summary = "Add a new Child", description = "Add a new Child", responses = {
                        @ApiResponse(responseCode = "200", description = "Add a new Child successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Child.class)))
        })
        @PostMapping("/addChild")
        public ResponseEntity<?> addChild(@RequestBody ChildRequest childRequest) {
                Long parentId = getCurrentUserId();
                if (parentId == null || !parentRepo.existsById(parentId)) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }
                Child addedChild = childService.addChild(parentId, childRequest);
                return toSuccessResult(addedChild, "Add child successful");
        }

        @Operation(summary = "Get child detail by ID", description = "Retrieve detail of a child owned by the current parent", responses = {
                        @ApiResponse(responseCode = "200", description = "Child detail returned successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ChildDetailResponse.class)))
        })
        @GetMapping("/detail")
        public ResponseEntity<?> getChildDetail(@RequestParam(value = "childId") Long childId) {
                Long parentId = getCurrentUserId();
                if (parentId == null) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }

                return childRepo.findById(childId)
                                .filter(c -> parentId.equals(c.getParentId()))
                                .<ResponseEntity<?>>map(c -> {
                                        ChildDetailResponse dto = ChildDetailResponse.builder()
                                                        .mrid(c.getMrid())
                                                        .fullName(c.getFullName())
                                                        .profileUrl(c.getProfileUrl())
                                                        .cloudinaryPublicId(c.getCloudinaryPublicId())
                                                        .dob(c.getDob())
                                                        .candyNumber(c.getCandyNumber())
                                                        .createdDate(c.getCreatedDate())
                                                        .build();
                                        return toSuccessResult(dto, "Get child detail successful");
                                })
                                .orElseGet(() -> toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND));
        }

        @Operation(summary = "Add candy for child", description = "Increase candy number of a child", responses = {
                        @ApiResponse(responseCode = "200", description = "Add candy successful", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Child.class)))
        })
        @PostMapping("/add-candy")
        public ResponseEntity<?> addCandy(
                        @RequestParam("childId") Long childId,
                        @RequestParam("candyNumber") Integer candyNumber) {
                Long parentId = getCurrentUserId();
                if (parentId == null) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }

                return childRepo.findById(childId)
                                .filter(c -> parentId.equals(c.getParentId()))
                                .<ResponseEntity<?>>map(c -> toSuccessResult(
                                                childService.addCandy(childId, candyNumber != null ? candyNumber : 0),
                                                "Add candy successful"))
                                .orElseGet(() -> toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND));
        }

        @Operation(summary = "Subtract candy for child", description = "Decrease candy number of a child", responses = {
                        @ApiResponse(responseCode = "200", description = "Subtract candy successful", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Child.class)))
        })
        @PostMapping("/delete-candy")
        public ResponseEntity<?> deleteCandy(
                        @RequestParam("childId") Long childId,
                        @RequestParam("candyNumber") Integer candyNumber) {
                Long parentId = getCurrentUserId();
                if (parentId == null) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }

                return childRepo.findById(childId)
                                .filter(c -> parentId.equals(c.getParentId()))
                                .<ResponseEntity<?>>map(c -> toSuccessResult(
                                                childService.subtractCandy(childId,
                                                                candyNumber != null ? candyNumber : 0),
                                                "Subtract candy successful"))
                                .orElseGet(() -> toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND));
        }

        @Operation(summary = "Get study report for a child",
                description = "Return summary report for a child: completed topics, completed vocabs, total minutes, minutes in last 7 days",
                responses = {
                        @ApiResponse(responseCode = "200", description = "Report returned successfully",
                                content = @Content(mediaType = "application/json",
                                        schema = @Schema(implementation = ChildDetailResponse.class)))
                })
        @GetMapping("/report")
        public ResponseEntity<?> getChildReport(@RequestParam("childId") Long childId) {
                Long parentId = getCurrentUserId();
                if (parentId == null) {
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }

                return childRepo.findById(childId)
                        .filter(c -> parentId.equals(c.getParentId()))
                        .<ResponseEntity<?>>map(c -> toSuccessResult(
                                childReportService.getReport(childId),
                                "Get child report successful"))
                        .orElseGet(() -> toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND));
        }

        @Operation(summary = "Upload child avatar", description = "Upload avatar image for a child", responses = {
                @ApiResponse(responseCode = "200", description = "Upload successful")
        })
        @PostMapping(value = "/upload-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
        public ResponseEntity<?> uploadAvatar(
                        @RequestParam("childId") Long childId,
                        @RequestPart("file") MultipartFile file) {
                log.info("uploadAvatar called for childId: {}, file: {}, size: {}",
                        childId,
                        file != null ? file.getOriginalFilename() : "null",
                        file != null ? file.getSize() : 0);

                Long parentId = getCurrentUserId();
                log.info("Current user ID: {}", parentId);

                if (parentId == null) {
                        log.error("Parent not found for ID: {}", parentId);
                        return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
                }

                return childRepo.findById(childId)
                        .filter(c -> parentId.equals(c.getParentId()))
                        .<ResponseEntity<?>>map(child -> {
                                try {
                                        log.info("Calling cloudinaryService.uploadChildAvatar for childId: {}", childId);
                                        CloudinaryService.CloudinaryUploadResult result =
                                                cloudinaryService.uploadChildAvatar(childId, file);
                                        log.info("Upload successful, secureUrl: {}", result.secureUrl());

                                        child.setProfileUrl(result.secureUrl());
                                        child.setCloudinaryPublicId(result.publicId());
                                        childRepo.save(child);

                                        log.info("Avatar updated successfully for child: {}", childId);
                                        return toSuccessResult(child, "Upload avatar successful");
                                } catch (IllegalArgumentException ex) {
                                        log.error("IllegalArgumentException in uploadAvatar: {}", ex.getMessage(), ex);
                                        return toExceptionResult(ex.getMessage(), RETURN_CODE_ERROR_NOTFOUND);
                                } catch (RuntimeException ex) {
                                        log.error("RuntimeException in uploadAvatar: {}", ex.getMessage(), ex);
                                        return toExceptionResult("Upload avatar failed: " + ex.getMessage(), RETURN_CODE_ERROR_NOTFOUND);
                                } catch (Exception ex) {
                                        log.error("Unexpected exception in uploadAvatar: {}", ex.getMessage(), ex);
                                        return toExceptionResult("Upload avatar failed: " + ex.getMessage(), RETURN_CODE_ERROR_NOTFOUND);
                                }
                        })
                        .orElseGet(() -> {
                                log.error("Child not found or does not belong to parent. childId: {}, parentId: {}", childId, parentId);
                                return toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND);
                        });
        }

}
