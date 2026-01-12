package com.example.englishservice.controller;
import com.example.englishservice.common.utils.SecurityUtils;
import com.example.englishservice.domain.model.Topic;
import com.example.englishservice.service.ChildVocabService;
import com.example.englishservice.repository.ChildRepo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND;
@Slf4j
@RestController
@RequestMapping("/child-vocab")
@RequiredArgsConstructor
public class ChildVocabController extends CommonController {

    private final ChildVocabService childVocabService;
    private final ChildRepo childRepo;

    @Operation(
            summary = "Create a new Child Vocab",
            description = "Create a new Child Vocab entity with provided details",
            responses = {
                    @ApiResponse(responseCode = "200", description = "created successfully successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = Topic.class)))
            }
    )
    @PostMapping("/create")
    public ResponseEntity<?> createChildVocab(
            @RequestParam("child_id") Long childId,
            @RequestParam("vocab_id") Long vocabId) {
        Long parentId = SecurityUtils.getCurrentUserId();
        if (parentId == null) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        boolean owned = childRepo.findById(childId)
                .map(c -> parentId.equals(c.getParentId()))
                .orElse(false);
        if (!owned) {
            return toExceptionResult("Child not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        childVocabService.createChildVocab(childId, vocabId);
        return toSuccessResultNull();
    }
}
