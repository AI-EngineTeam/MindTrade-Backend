package com.mindtrade.backend.questionBank;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.mindtrade.backend.question.Question;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

public interface QuestionsService {
    ResponseEntity<?> get(String id);

    ResponseEntity<?> learn(String id);
    void image(String id, HttpServletResponse response);
    ResponseEntity<?> published(Map<String, Object> filter);
    ResponseEntity<?> creations();
    ResponseEntity<?> subscriptions();
    ResponseEntity<?> save(String type, Object data, String id);
    ResponseEntity<?> upload(MultipartFile image, String id, String type);
    ResponseEntity<?> publish(String id);
    ResponseEntity<?> purchase(String id);

    ResponseEntity<?> saveQuestionSet(String type, Object data, String id, String questionBank, Integer tpId);

    ResponseEntity<?> saveQuestion(String param, Question question);

    ResponseEntity<?> getQuestionListForSet(String questionSetId);

    ResponseEntity<?> getQuestion(Integer questionId, String questionSetId);

    ResponseEntity<?> getQuestionSets(String questionBankId);

    ResponseEntity<?> ownsQuestionBank(String id);

    ResponseEntity<?> attemptQuestionSet(String id);

    ResponseEntity<?> getSubmissions(String setId);
    ResponseEntity<?> submitAssessment(AssessmentSubmission submission) throws JsonProcessingException;

    void message(String id, String message, String receiver);

    ResponseEntity<?> messageList(String questionBank, String profile, String param);

    ResponseEntity<?> statistics(String id);
}
