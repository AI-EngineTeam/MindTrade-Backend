package com.mindtrade.backend.streaming;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
public class StreamingController {

    private final StreamingService streamingService;

    @GetMapping(value = "stream/{course}/{video}", produces = "video/mp4")
    public Mono<Resource> streamVideo(@PathVariable String course, @PathVariable String video){
        return streamingService.streamVideo(course, video);
    }


}
