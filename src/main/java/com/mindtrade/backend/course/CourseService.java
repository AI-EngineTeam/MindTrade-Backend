package com.mindtrade.backend.course;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface CourseService {

    ResponseEntity<?> get(String id);

    ResponseEntity<?> save(Course course);

    ResponseEntity<?> list();

    ResponseEntity<?> getCourseCategories();

    ResponseEntity<?> upload(MultipartFile upload, String id);

    void getImage(String id, HttpServletResponse response);

    ResponseEntity<?> published();

    ResponseEntity<?> unpublished();

    ResponseEntity<?> publish(String id);

    ResponseEntity<?> ownedCourses();

    ResponseEntity<?> ownsCourse(String id);

    ResponseEntity<?> uploadIntro(MultipartFile file, String id);

    ResponseEntity<?> update(String type,Object data, String id);


    ResponseEntity<?> downloadFile(String course, String file, HttpServletResponse response);

    ResponseEntity<?> learnCourse(String course);

    void message(String id, String message, String receiver);
    ResponseEntity<?> messageList(String course, String profile, String param);
    ResponseEntity<?> userMessageList(Integer conversationId);

    ResponseEntity<?> statistics(String id);
}
