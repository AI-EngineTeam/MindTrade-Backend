package com.mindtrade.backend.subscriptions;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface SubscriptionService {
    SseEmitter notifications(HttpServletRequest request);
    void send(Integer username, Object message);

}
