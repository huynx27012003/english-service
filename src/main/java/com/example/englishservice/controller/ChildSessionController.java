package com.example.englishservice.controller;

import com.example.englishservice.domain.model.Child;
import com.example.englishservice.domain.model.ChildSession;
import com.example.englishservice.domain.request.ChildSessionIdRequest;
import com.example.englishservice.domain.request.ChildSessionStartRequest;
import com.example.englishservice.repository.ChildRepo;
import com.example.englishservice.repository.ParentRepo;
import com.example.englishservice.service.ChildSessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND;
import static com.example.englishservice.common.utils.SecurityUtils.getCurrentUserId;

@Slf4j
@RestController
@RequestMapping("/child/session")
@RequiredArgsConstructor
public class ChildSessionController extends CommonController {

    private final ChildSessionService childSessionService;
    private final ParentRepo parentRepo;
    private final ChildRepo childRepo;

    @Operation(
            summary = "Start study session for a child",
            description = "Create a new study session for the given childId. Closes any previous open session of that child.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Session started successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ChildSession.class)))
            }
    )
    @PostMapping("/start")
    public ResponseEntity<?> startSession(@RequestBody ChildSessionStartRequest request) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        if (request == null || request.getChildId() == null) {
            return toExceptionResult("childId is required", RETURN_CODE_ERROR_NOTFOUND);
        }

        Child child = childRepo.findById(request.getChildId()).orElse(null);
        if (child == null || !parentId.equals(child.getParentId())) {
            return toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND);
        }

        ChildSession session = childSessionService.startSession(request.getChildId());
        return toSuccessResult(session, "Start session successful");
    }

    @Operation(
            summary = "Send heartbeat for study session",
            description = "Update last active time for the given sessionId in Redis.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Heartbeat accepted")
            }
    )
    @PostMapping("/heartbeat")
    public ResponseEntity<?> heartbeat(@RequestBody ChildSessionIdRequest request) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        if (request == null || request.getSessionId() == null) {
            return toSuccessResultNull();
        }
        childSessionService.heartbeat(request.getSessionId());
        return toSuccessResultNull();
    }

    @Operation(
            summary = "End study session",
            description = "End a study session and compute duration based on start and last active time.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Session ended successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ChildSession.class)))
            }
    )
    @PostMapping("/end")
    public ResponseEntity<?> endSession(@RequestBody ChildSessionIdRequest request) {
        Long parentId = getCurrentUserId();
        if (parentId == null || !parentRepo.existsById(parentId)) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        if (request == null || request.getSessionId() == null) {
            return toExceptionResult("sessionId is required", RETURN_CODE_ERROR_NOTFOUND);
        }

        try {
            ChildSession session = childSessionService.endSession(request.getSessionId());
            return toSuccessResult(session, "End session successful");
        } catch (IllegalArgumentException ex) {
            log.warn("End session error", ex);
            return toExceptionResult("Session not found", RETURN_CODE_ERROR_NOTFOUND);
        }
    }
}

