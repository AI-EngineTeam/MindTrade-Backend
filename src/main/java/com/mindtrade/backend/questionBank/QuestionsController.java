package com.mindtrade.backend.questionBank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.mindtrade.backend.question.Question;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/questions")
@RequiredArgsConstructor
public class QuestionsController {
    
    private final QuestionsService questionsService;


    // Data For Specific
    @PostMapping("/get")
    public ResponseEntity<?> get(@RequestParam String id) {
        return questionsService.get(id);
    }
    @PostMapping("/learn")
    public ResponseEntity<?> learn(@RequestParam String id) {
        return questionsService.learn(id);
    }
    @PostMapping("/image")
    public void image(@RequestParam String id, HttpServletResponse response) {
        questionsService.image(id, response);
    }

    // Lists
    @PostMapping("/published")
    public ResponseEntity<?> published(@RequestBody Map<String, Object> filter) {
        return questionsService.published(filter);
    }
    @GetMapping("/creations")
    public ResponseEntity<?> creations() {
        return questionsService.creations();
    }
    @GetMapping("/subscriptions")
    public ResponseEntity<?> subscriptions() {
        return questionsService.subscriptions();
    }

    // Creation/Edit
    @PostMapping("/{type}/save")
    public ResponseEntity<?> save( @PathVariable String type, @RequestParam(required = false) String id, @RequestParam Object data) {
        return questionsService.save(type,data, id);
    }

    @PostMapping("/{type}/upload")
    public ResponseEntity<?> upload(@PathVariable String type, @RequestParam String id, @RequestParam MultipartFile file) {
        return questionsService.upload(file, id, type);
    }

    @PostMapping("/publish")
    public ResponseEntity<?> publish(@RequestParam String id) {
        return questionsService.publish(id);
    }

    // Buying
    @PostMapping("/purchase")
    public ResponseEntity<?> purchase(@RequestParam String id) {
        return questionsService.purchase( id);
    }

    // Question Set
    @PostMapping("/set/{type}/save")
    public ResponseEntity<?> saveQuestionSet( @PathVariable String type,
                                              @RequestParam(required = false) String id,
                                              @RequestParam(required = false) String qbId,
                                              @RequestParam(required = false) Integer tpId,
                                              @RequestParam Object data) {
        return questionsService.saveQuestionSet(type, data, id, qbId, tpId);
    }
    @PostMapping("/set/attempt")
    public ResponseEntity<?> attemptQuestionSet( @RequestParam String id) {
        return questionsService.attemptQuestionSet(id);
    }
    @PostMapping("/set/submissions")
    public ResponseEntity<?> getSubmissions( @RequestParam String id) {
        return questionsService.getSubmissions(id);
    }
    @PostMapping("/submit-assessment")
    public ResponseEntity<?> submitAssessment(@RequestBody AssessmentSubmission submission) throws JsonProcessingException {
        return questionsService.submitAssessment(submission);
    }
    @PostMapping("/get-question-sets")
    public ResponseEntity<?> getQuestionSets( @RequestParam("id") String questionBankId) {
        return questionsService.getQuestionSets(questionBankId);
    }

    @PostMapping("/set/question-list")
    public ResponseEntity<?> getQuestionListForSet(@RequestParam("id") String questionSetId) {
        return questionsService.getQuestionListForSet(questionSetId);
    }

    // Question
    @PostMapping("/question/{type}/save")
    public ResponseEntity<?> saveQuestion(@PathVariable String type, @RequestBody Question question) {
        return questionsService.saveQuestion(type, question);
    }
    @PostMapping("/get-question")
    public ResponseEntity<?> getQuestion(@RequestParam("qId") Integer questionId, @RequestParam("qsId") String questionSetId) {
        return questionsService.getQuestion(questionId, questionSetId);
    }
    @PostMapping("/owns")
    public ResponseEntity<?> ownsQuestionBank(@RequestParam String id) {
        return questionsService.ownsQuestionBank(id);
    }
    @PostMapping("/{id}/send-message")
    public void message(@PathVariable String id, @RequestParam String message, @RequestParam(required = false) String receiver){
        questionsService.message(id, message, receiver);
    }
    @PostMapping("/messages")
    public ResponseEntity<?> messageList(@RequestParam String questionBank,
                                         @RequestParam(required = false) String profile,
                                         @RequestParam(required = false) String param

    ) {
        return questionsService.messageList(questionBank, profile, param);
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<?> statistics(@PathVariable String id) {
        return questionsService.statistics(id);
    }

}
