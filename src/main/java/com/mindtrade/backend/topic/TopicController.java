package com.mindtrade.backend.topic;


import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/course/chapter/topic")
public class TopicController {

    private final TopicService topicService;

    @PostMapping("/view")
    public ResponseEntity<?> viewTopic(@RequestParam Integer id) {
        return topicService.getTopic(id, "view", null);
    }
    @PostMapping("/{sourceType}/{param}")
    public ResponseEntity<?> viewTopicForModification(@PathVariable String param,@PathVariable String sourceType, @RequestParam Integer id) {
        return topicService.getTopic(id,sourceType, param);
    }
    @PostMapping("/delete-video")
    public ResponseEntity<?> deleteVideo(@RequestParam Integer topicId) {
        return topicService.deleteVideo(topicId);
    }
    @PostMapping("/delete-file")
    public ResponseEntity<?> deleteFile(@RequestParam Integer id) {
        return topicService.fileDelete(id);
    }

    @PostMapping("/{param}/save")
    public ResponseEntity<?> saveTopic( @RequestParam(required = false) Integer id,
                                      @RequestParam(required = false) Integer chapterId,
                                      @PathVariable String param, @RequestParam String value
    ) {
        return topicService.saveTopic(id, chapterId, param, value);
    }

    @PostMapping("/delete")
    public ResponseEntity<?> deleteTopic(@RequestParam Integer id) {
        return topicService.deleteTopic(id);
    }

    @PostMapping("/list")
    public ResponseEntity<?> list(@RequestParam("id") Integer chapterId) {
        return topicService.list(chapterId);
    }
    @PostMapping("/{param}/upload")
    public ResponseEntity<?> fileUpload(@RequestParam Integer id,
                                         @PathVariable String param,
                                         @RequestParam(required = false) Double duration,
                                         @RequestParam MultipartFile file) {
        return topicService.fileUpload(file, id, param, duration);
    }
    @PostMapping("/complete")
    public void completeTopic(@RequestParam Integer id) {
        topicService.completeTopic(id);
    }
    @PostMapping("/practice-assessment/questions")
    public ResponseEntity<?> practiceQuestions(@RequestParam Integer id) {
        return topicService.practiceQuestions(id);
    }
    @PostMapping("/practice-assessment/submit")
    public ResponseEntity<?> practiceSubmit(@RequestBody AssessmentSubmission submission) throws JsonProcessingException {
        return topicService.practiceSubmit(submission);
    }

}
