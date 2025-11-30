package com.mindtrade.backend.conversations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/conversations")
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping("/")
    public ResponseEntity<?> getConversations() {
        return conversationService.getConversations();
    }

    @PostMapping("/{userLink}/send")
    public ResponseEntity<?> sendMessage(@PathVariable String userLink, @RequestParam String message) {
        return conversationService.sendMessage(userLink, message);
    }
    @PostMapping("/{userLink}/get")
    public ResponseEntity<?> getMessages(@PathVariable String userLink, @RequestParam(defaultValue = "0") Integer page) {
        return conversationService.getMessages(userLink, page);
    }

    @PostMapping("/group/create")
    public ResponseEntity<?> createGroup(@RequestParam String name, @RequestParam(required = false) MultipartFile image) {
        return conversationService.createGroup(name, image);
    }

    @PostMapping("/group/{groupLink}/send")
    public ResponseEntity<?> sendGroupMessage(@PathVariable String groupLink, @RequestParam String message) {
        return conversationService.sendGroupMessage(groupLink, message);
    }
    @PostMapping("/group/{groupLink}/get")
    public ResponseEntity<?> getGroupMessages(@PathVariable String groupLink, @RequestParam(defaultValue = "0") Integer page) {
        return conversationService.getGroupMessages(groupLink, page);
    }

}
