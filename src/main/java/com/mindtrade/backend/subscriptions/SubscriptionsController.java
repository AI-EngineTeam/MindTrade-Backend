package com.mindtrade.backend.subscriptions;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/subscribe")
public class SubscriptionsController {

    private final SubscriptionService subscriptionService;

    @GetMapping(value = "/notifications", produces = "text/event-stream")
    public SseEmitter notifications(HttpServletRequest request) {
        return subscriptionService.notifications(request);
    }

}
