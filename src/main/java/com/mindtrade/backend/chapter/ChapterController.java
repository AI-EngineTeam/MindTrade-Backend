package com.mindtrade.backend.chapter;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/course/chapter")
@RequiredArgsConstructor
public class ChapterController {
    private final ChapterService chapterService;

    @PostMapping("/{param}/save")
    public ResponseEntity<?> save(@PathVariable String param,
                                  @RequestParam(required = false) Integer id,
                                  @RequestParam(required = false) String course,
                                  @RequestParam String value
    ) {
        return chapterService.save(param, value, id, course);
    }

    @PostMapping("/list")
    public ResponseEntity<?> list(@RequestParam("id") Integer courseId) {
        return chapterService.list(courseId);
    }
}
