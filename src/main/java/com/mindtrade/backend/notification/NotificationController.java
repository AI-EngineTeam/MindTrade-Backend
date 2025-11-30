package com.mindtrade.backend.notification;

import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final DbExecutionService dbService;
    private final JdbcTemplate template;
    private final UserService userService;

    @GetMapping()
    public ResponseEntity<?> getNotifications(){
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userService.currentUserId());
        return ResponseEntity.ok(dbService.executeStoredProcedure("sp_get_notifications", params).get("#result-set-1"));
    }
    @GetMapping("/unread-count")
    public ResponseEntity<?> getUnreadCount(){
        return new ResponseEntity<>(template.queryForObject("SELECT COUNT(id) FROM notification WHERE user_id = ? AND is_read = false", Integer.class, userService.currentUserId()), HttpStatus.OK);
    }

    @PostMapping("/read")
    public void markRead(@RequestParam Integer id){
        template.update("UPDATE notification SET is_read = TRUE WHERE user_id = ? AND id = ?", userService.currentUserId(), id);
    }
}
