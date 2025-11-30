package com.mindtrade.backend.conversations;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface ConversationService {

    ResponseEntity<?> getConversations();

    ResponseEntity<?> sendMessage(String id, String message);

    ResponseEntity<?> getMessages(String userLink, Integer page);

    ResponseEntity<?> createGroup(String name, MultipartFile image);

    ResponseEntity<?> sendGroupMessage(String groupLink, String message);

    ResponseEntity<?> getGroupMessages(String groupLink, Integer page);
}
