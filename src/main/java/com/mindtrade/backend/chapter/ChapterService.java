package com.mindtrade.backend.chapter;

import org.springframework.http.ResponseEntity;

public interface ChapterService {

    ResponseEntity<?> save(String param, String value, Integer id, String course);

    ResponseEntity<?> list(Integer courseId);
}
