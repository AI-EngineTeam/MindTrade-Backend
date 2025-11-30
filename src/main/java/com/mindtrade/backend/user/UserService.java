package com.mindtrade.backend.user;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface UserService {

    Integer currentUserId();
    ResponseEntity<?> checkToken(HttpServletResponse response);

    ResponseEntity<?> register(String username, String password, String firstName, String lastName, String phoneNumber, MultipartFile image);

    ResponseEntity<?> authenticate(String username, String password) throws IllegalAccessException;

//    ResponseEntity<?> update(String firstName, String lastName, String phoneNumber, MultipartFile image);

    String currentUsername();

    ResponseEntity<?> getInstructors();

    Integer getUserByLink(String userLink);

    void getMyImage(HttpServletResponse response);
    void getProfileImage(String profileLink, HttpServletResponse response);


    ResponseEntity<?> myProfile();
    ResponseEntity<?> getProfile(String profileLink, HttpServletResponse response);

    ResponseEntity<?> update(String source, String value, MultipartFile image);

    ResponseEntity<?> updateLinks(String facebook, String linkedin, String github, String other);

    ResponseEntity<?> updateImage(MultipartFile image);

    ResponseEntity<?> verifyPassword(String password);

    ResponseEntity<?> changePassword(String password, Boolean resetTokens);

    ResponseEntity<?> forgotPasswordRequestOTP(String email);

    ResponseEntity<?> forgotPasswordValidateOTP(String email, String otp);

    ResponseEntity<?> forgotPasswordSetNewPassword(String email, String password, String token);
}
