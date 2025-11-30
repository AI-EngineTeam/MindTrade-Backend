package com.mindtrade.backend.conversations;

import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.user.UserService;
import com.mindtrade.backend.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

import static org.springframework.http.HttpStatus.OK;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService{

    private final JdbcTemplate jdbcTemplate;
    private final UserService userService;
    private final DbExecutionService dbService;

    @Override
    public ResponseEntity<?> getConversations() {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userService.currentUserId());
        return new ResponseEntity<>(dbService.executeStoredProcedure("sp_get_conversations", params).get("#result-set-1"), OK);

    }

    @Override
    public ResponseEntity<?> sendMessage(String id, String message) {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("userId", userService.currentUserId());
        params.put("recipientId", userService.getUserByLink(id));
        params.put("sentMessage", message);
        params.put("sentFile", null);
        dbService.executeFunction("fn_send_message", params);
        return new ResponseEntity<>("Message Sent", OK);
    }

    @Override
    public ResponseEntity<?> getMessages(String userLink, Integer page) {
        return this.getMessages(userService.getUserByLink(userLink), "user", page );
    }

    @Override
    public ResponseEntity<?> createGroup(String name, MultipartFile image) {
        String link = UUID.randomUUID().toString();
        int saved = jdbcTemplate.update("INSERT INTO group_conversation (group_name, link, created_by) VALUES (?, ?, ?) ", name,link, userService.currentUserId() );
        if(saved == 0){
            link = UUID.randomUUID().toString();
            saved = jdbcTemplate.update("INSERT INTO group_conversation (group_name, link, created_by) VALUES (?, ?, ?) ", name,link, userService.currentUserId() );
        }
        return Utils.success("Group Created", link);
    }

    @Override
    public ResponseEntity<?> sendGroupMessage(String groupLink, String message) {
        Integer groupId = jdbcTemplate.queryForObject("SELECT id FROM group_conversation where link = ?",Integer.class, groupLink );
        int saved = jdbcTemplate.update("INSERT INTO group_conversation_messages (convo_id, message, sent_by) VALUES (?, ?, ?) ", groupId,message, userService.currentUserId() );

        return saved > 0 ? ResponseEntity.ok("Message Sent") : Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> getGroupMessages(String groupLink, Integer page) {
        return this.getMessages(jdbcTemplate.queryForObject("SELECT  id from group_conversation WHERE link ? ", Integer.class, groupLink), "group", page );
    }

    private ResponseEntity<?> getMessages(Integer sourceId, String source, Integer page){
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("myId", userService.currentUserId());
        params.put("sourceId", sourceId);
        params.put("offsetBy", page * 100);
        params.put("source", source);
        return new ResponseEntity<>(dbService.executeStoredProcedure("sp_get_last_messages", params).get("#result-set-1"), OK);

    }

}
