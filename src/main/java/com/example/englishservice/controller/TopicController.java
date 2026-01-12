package com.example.englishservice.controller;

import com.example.englishservice.common.utils.SecurityUtils;
import com.example.englishservice.domain.response.CustomTopicResponse;
import com.example.englishservice.domain.model.Topic;
import com.example.englishservice.domain.request.CustomTopicRequest;
import com.example.englishservice.service.TopicService;
import com.example.englishservice.service.VocabService;
import com.example.englishservice.repository.TopicRepo;
import com.example.englishservice.repository.ChildRepo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
// import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import static com.example.englishservice.common.Constants.API_RESPONSE.RETURN_CODE_ERROR_NOTFOUND;
@Slf4j
@RestController
@RequestMapping("/topic")
@RequiredArgsConstructor
public class TopicController extends CommonController {
    public final TopicService topicService;
    public final VocabService vocabService;
    private final TopicRepo topicRepo;
    private final ChildRepo childRepo;
    @Operation(
            summary = "Get All Topic",
            description = "Retrieve a list of topic",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of topic returned successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = Topic.class)))
            }
    )
    @GetMapping("/get-all")
    public ResponseEntity<?> getTopic(){
        return toSuccessResult(topicService.getAllTopics(), "Get topics successful");
    }
    @Operation(
            summary = "Get Vocab of Topic with completed status",
            description = "Retrieve a list of Vocab by topicId and childId (type: default/custom/premium)",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List of vocab returned successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = Topic.class)))
            }
    )
    @GetMapping("/get-vocab")
    public ResponseEntity<?> getVocabs(
            @RequestParam(name = "topicId") Long topicId,
            @RequestParam(name = "childId") Long childId){
        if (!topicRepo.existsById(topicId)) {
            return toExceptionResult("Topic not found",RETURN_CODE_ERROR_NOTFOUND);
        }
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
        return toSuccessResult(vocabService.getVocabsByTopicAndChild(topicId, childId), "Get vocabs by topic successful");
    }
    @Operation(
            summary = "delete a custom topic",
            description = "delete a custom topic by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "delete successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = Topic.class)))
            }
    )
    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteCustomTopic(@RequestParam("topic_id") Long topic_id) {
        Long parentId = SecurityUtils.getCurrentUserId();
        if (parentId == null) {
            return toExceptionResult("Parent not found", RETURN_CODE_ERROR_NOTFOUND);
        }
        try {
            topicService.deleteTopic(topic_id, parentId);
            return toSuccessResultNull();
        } catch (IllegalArgumentException ex) {
            return toExceptionResult(ex.getMessage(), RETURN_CODE_ERROR_NOTFOUND);
        }
    }

    @Operation(
            summary = "Create custom topic with vocab list",
            description = "Create a topic (type=custom) and vocab items (type=custom) with word and meaning",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Created successfully",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = CustomTopicResponse.class)))
            }
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = CustomTopicRequest.class))
    )
    @PostMapping("/create-topic")
    public ResponseEntity<?> createCustomTopic(@RequestBody CustomTopicRequest request) {
        CustomTopicResponse response = topicService.createCustomTopic(request);
        return toSuccessResult(response, "Create custom topic successful");
    }
}
