package com.mindtrade.backend.course;


import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
//
    @GetMapping("/categories")
    public ResponseEntity<?> getCourseCategories() {
        return courseService.getCourseCategories();
    }
    @PostMapping("/get")
    public ResponseEntity<?> get(@RequestParam String id) {
        return courseService.get(id);
    }

    @PostMapping("/{id}/send-message")
    public void message(@PathVariable String id, @RequestParam String message, @RequestParam(required = false) String receiver){
        courseService.message(id, message, receiver);
    }
    @PostMapping("/messages")
    public ResponseEntity<?> messageList(@RequestParam String course,
                                         @RequestParam(required = false) String profile,
                                         @RequestParam(required = false) String param

    ) {
        return courseService.messageList(course, profile, param);
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<?> statistics(@PathVariable String id) {
        return courseService.statistics(id);
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Course course) {
        return courseService.save(course);
    }
    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam String id, @RequestParam MultipartFile image) {
        return courseService.upload(image, id);
    }
    @PostMapping("/upload-intro")
    public ResponseEntity<?> uploadIntro(@RequestParam String id, @RequestParam MultipartFile file) {
        return courseService.uploadIntro(file, id);
    }
    @PostMapping("/update/{type}")
    public ResponseEntity<?> update(@RequestParam String id,@RequestParam Object data, @PathVariable String type) {
        return courseService.update(type,data, id);
    }

    @PostMapping("/publish")
    public ResponseEntity<?> publish(@RequestParam String id) {
        return courseService.publish(id);
    }
    @PostMapping("/get-image")
    public void getImage(@RequestParam String id, HttpServletResponse response) {
        courseService.getImage(id, response);
    }
    @PostMapping("/owns-course")
    public ResponseEntity<?> ownsCourse(@RequestParam String id) {
        return courseService.ownsCourse(id);
    }
    @GetMapping("/list")
    public ResponseEntity<?> list() {
        return courseService.list();
    }
    @GetMapping("/owned")
    public ResponseEntity<?> ownedCourses() {
        return courseService.ownedCourses();
    }
    @GetMapping("/unpublished")
    public ResponseEntity<?> unpublished() {
        return courseService.unpublished();
    }
    @GetMapping("/published")
    public ResponseEntity<?> published() {
        return courseService.published();
    }
    @GetMapping("/{course}/{file}/download")
    public ResponseEntity<?> downloadFile(@PathVariable String course, @PathVariable String file, HttpServletResponse response) {
        return courseService.downloadFile(course, file, response);
    }

    @GetMapping("/{course}/learn")
    public ResponseEntity<?> learnCourse(@PathVariable String course) {
        return courseService.learnCourse(course);
    }
}
