package com.mindtrade.backend.question;

import org.springframework.http.ResponseEntity;

public interface QuestionService {

    ResponseEntity<?> save(Question question);

    ResponseEntity<?> list(Integer topicId);

    ResponseEntity<?> delete(Integer id);
}
