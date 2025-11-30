package com.mindtrade.backend.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UsersController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestParam String username,
                                      @RequestParam String password,
                                      @RequestParam String firstName,
                                      @RequestParam String lastName,
                                      @RequestParam(required = false) String phoneNumber,
                                      @RequestParam(required = false) MultipartFile image){
        return userService.register(username, password, firstName, lastName, phoneNumber, image);
    }
    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@RequestParam String username, @RequestParam String password) throws IllegalAccessException {
        return userService.authenticate(username, password);
    }

//    @PostMapping("/update")
//    public ResponseEntity<?> update(@RequestParam String firstName,
//                                    @RequestParam String lastName,
//                                    @RequestParam(required = false) String phoneNumber,
//                                    @RequestParam(required = false) MultipartFile image){
//        return userService.update(firstName, lastName, phoneNumber, image);
//    }
    @PostMapping("/update-image")
    public ResponseEntity<?> updateImage(@RequestBody MultipartFile image){
        return userService.updateImage(image);
    }

    @PostMapping("/{source}/update")
    public ResponseEntity<?> update( @PathVariable String source,
                                     @RequestParam(required = false) String value,
                                     @RequestParam(required = false) MultipartFile image){
        return userService.update(source, value, image);
    }
    @PostMapping("/update-links")
    public ResponseEntity<?> updateLinks( @RequestParam(required = false) String facebook,
                                     @RequestParam(required = false) String linkedin,
                                     @RequestParam(required = false) String other,
                                     @RequestParam(required = false) String github){
        return userService.updateLinks(facebook, linkedin, github, other);
    }

    @GetMapping("/check")
    public ResponseEntity<?> checkToken(HttpServletRequest request, HttpServletResponse response) {
        return userService.checkToken(response);
    }

    @GetMapping("/my-image")
    public void getMyImage(HttpServletResponse response) {
        userService.getMyImage(response);
    }

    @GetMapping("/my-profile")
    public ResponseEntity<?> myProfile() {
       return userService.myProfile();
    }
    @GetMapping("/profile/{profileLink}")
    public ResponseEntity<?> getProfile(@PathVariable String profileLink, HttpServletResponse response) {
       return userService.getProfile(profileLink, response);
    }
    @GetMapping("/profile-image/{profileLink}")
    public void getProfileImage(@PathVariable String profileLink, HttpServletResponse response) {
        userService.getProfileImage(profileLink, response);
    }

    @GetMapping("/instructors")
    public ResponseEntity<?> getInstructors() {
        return userService.getInstructors();
    }
    @PostMapping("/verify-password")
    public ResponseEntity<?> verifyPassword(@RequestParam String password) {
        return userService.verifyPassword(password);
    }
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestParam String password, @RequestParam Boolean resetTokens) {
        return userService.changePassword(password, resetTokens);
    }

    @PostMapping("/forgot-password/request-otp")
    public ResponseEntity<?> forgotPasswordRequestOTP(@RequestParam String email) {
        return userService.forgotPasswordRequestOTP(email);
    }
    @PostMapping("/forgot-password/validate-otp")
    public ResponseEntity<?> forgotPasswordValidateOTP(@RequestParam String email, @RequestParam String otp) {
        return userService.forgotPasswordValidateOTP(email, otp);
    }
    @PostMapping("/forgot-password/set-new-password")
    public ResponseEntity<?> forgotPasswordSetNewPassword(@RequestParam String email,@RequestParam String password,@RequestParam String token) {
        return userService.forgotPasswordSetNewPassword(email,password, token);
    }

}
