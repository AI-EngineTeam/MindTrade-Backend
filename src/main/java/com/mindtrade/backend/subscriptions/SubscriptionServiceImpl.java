package com.mindtrade.backend.subscriptions;

import com.mindtrade.backend.user.User;
import com.mindtrade.backend.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.mindtrade.backend.utils.Utils.isValidString;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService{

    private final UserService userService;
    private final HashMap<String, SseEmitter> subscriptions = new HashMap<>();
    private final HashMap<Integer, HashSet<String>> notifications = new HashMap<>();

    @Override
    public SseEmitter notifications(HttpServletRequest request) {
        Integer user = userService.currentUserId();
        String eventId = request.getHeader("event");
        if(!notifications.containsKey(user)){
            notifications.put(user, new HashSet<>());
        }
        notifications.get(user).add(eventId);
        if(subscriptions.containsKey(eventId)){
            try{
                subscriptions.get(eventId).complete();
            } catch (Exception ignored){}
        }
        SseEmitter emitter = new SseEmitter(100*1000L);
        subscriptions.put(eventId, emitter);
        ExecutorService sseMvcExecutor = Executors.newSingleThreadExecutor();
        sseMvcExecutor.execute(() -> {
            try {
                while (true){
                    try{
                        emitter.send(SseEmitter.event().id(eventId).name("heartbeat"));
                        Thread.sleep(10000);
                    } catch (Exception e){
                        break;
                    }
                }
            } catch (Exception ignored){};
        });
        return emitter;
    }

    @Override
    public void send(Integer user, Object message) {
        if(notifications.containsKey(user)){
            List<String> idleConnections = new ArrayList<>();
            for(String eventId : notifications.get(user).stream().toList()){
                try{
                    subscriptions.get(eventId).send(SseEmitter.event().id(eventId).name(eventId).data(message));
                } catch (Exception e){
                    idleConnections.add(eventId);
                    subscriptions.remove(eventId);
                }
            }
            if(!idleConnections.isEmpty()){
                idleConnections.forEach(notifications.get(user)::remove);
            }
        }


    }
}
