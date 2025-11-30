package com.mindtrade.backend.streaming;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Mono;

public interface StreamingService {
    Mono<Resource> streamVideo(String code, String video);
}
