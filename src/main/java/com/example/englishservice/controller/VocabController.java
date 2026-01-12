package com.example.englishservice.controller;

import com.example.englishservice.domain.model.Topic;
import com.example.englishservice.domain.response.VocabDetailResponse;
import com.example.englishservice.service.VocabService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/vocab")
@RequiredArgsConstructor
public class VocabController extends CommonController {
    public final VocabService vocabService;
    @Operation(
            summary = "delete a custom vocab",
            description = "delete a custom vocab by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "delete successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = Topic.class)))
            }
    )
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteCustomVocab(@RequestParam("vocab_id") Long vocabId) {
        vocabService.deleteCustomVocab(vocabId);
        return toSuccessResultNull();
    }

    @Operation(
            summary = "Get vocab detail",
            description = "Retrieve vocab detail by vocab_id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Vocab detail returned successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = VocabDetailResponse.class)))
            }
    )
    @GetMapping("/detail")
    public ResponseEntity<?> getVocabDetail(@RequestParam(name = "vocab_id") Long vocabId) {
        try {
            VocabDetailResponse detail = vocabService.getVocabDetail(vocabId);
            return toSuccessResult(detail, "Get vocab detail successful");
        } catch (RuntimeException e) {
            return toExceptionResult("Vocab not found", com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND);
        }
    }

    @Operation(
            summary = "Update vocab sound url",
            description = "Update the sound URL for a vocab by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Update successful")
            }
    )
    @PostMapping("/update-sound")
    public ResponseEntity<?> updateSoundUrl(@RequestParam("vocab_id") Long vocabId, @RequestParam("sound_url") String soundUrl) {
        vocabService.updateVocabSoundUrl(vocabId, soundUrl);
        return toSuccessResultNull();
    }

}
