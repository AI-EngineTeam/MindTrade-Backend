package com.mindtrade.backend.question;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/course/chapter/topic/question")
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Question question) {
        return questionService.save(question);
    }
    @PostMapping("/delete")
    public ResponseEntity<?> delete(@RequestParam Integer id) {
        return questionService.delete(id);
    }
    @PostMapping("/list")
    public ResponseEntity<?> list(@RequestParam("id") Integer topicId) {
        return questionService.list(topicId);
    }
}
