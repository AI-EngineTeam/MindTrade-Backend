package com.mindtrade.backend.topic;

import com.mindtrade.backend.assessment.model.submission.AssessmentSubmission;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface TopicService {

    ResponseEntity<?> getTopic(Integer id, String sourceType, String param);

    ResponseEntity<?> saveTopic(Integer id, Integer chapterId, String param, String value);


    ResponseEntity<?> list(Integer chapterId);


    ResponseEntity<?> practiceQuestions(Integer id);

    ResponseEntity<?> practiceSubmit(AssessmentSubmission submission) throws JsonProcessingException;

    ResponseEntity<?> fileUpload(MultipartFile file, Integer id, String param, Double duration);

    ResponseEntity<?> fileDelete(Integer id);

    void completeTopic(Integer id);

    ResponseEntity<?> deleteVideo(Integer topicId);

    ResponseEntity<?> deleteTopic(Integer id);
}
