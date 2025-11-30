package com.mindtrade.backend.user;

import com.mindtrade.backend.email.EmailService;
import com.mindtrade.backend.file.FileSaveStatus;
import com.mindtrade.backend.file.FileService;
import com.mindtrade.backend.security.JwtTokenService;
import com.mindtrade.backend.security.TokenResponse;
import com.mindtrade.backend.utils.Utils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.websocket.OnClose;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import static com.mindtrade.backend.user.Role.ADMIN;
import static com.mindtrade.backend.user.Role.PRODUCER;
import static com.mindtrade.backend.utils.Utils.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final TokenRepository tokenRepository;
    private final UserOTPRepository otpRepository;
    private final AuthenticationManager authenticationManager;
    private final JdbcTemplate jdbcTemplate;
    private final FileService fileService;
    private final EmailService emailService;
    @Value("${baseDir}")
    private String baseDir;
    private static final String ADMIN_TOKEN = "6b3e3e253c1778e3f1915d744ca3a94dccabc4a3aa9b67002ca0c3d5191b9748b102dac21889fbdf13932eaca94d2e2f07ebf85cbc37f849eb7d793e8a439337";
    private static final String PRODUCER_TOKEN = "a4d0db19d9672cb1996672d95fe073d9b4482c23ee00849a8741318bf6044506eb26c8f032ac0f309afea80fafe753b76c8380c754230efdaf855d1ac3beef38";
    private static final String USER_TOKEN = "5fa2d4436c38a863e1821efe30d79e5612fffeb304a80eb6b0a2f34180f82a153e3905e3c8b107ca7a93816e3a788943a31676f4cd33dec7e88e5a43049382d8";

    @Override
    public Integer currentUserId() {
        return repository.findIdByUsername(SecurityContextHolder.getContext().getAuthentication().getName()).orElse(0);
    }

    @Override
    public String currentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }


    @Override
    public ResponseEntity<?> checkToken(HttpServletResponse response) {
        User userDetails = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(Objects.nonNull(userDetails)) {
            response.setHeader("authorization", Objects.equals(userDetails.getRole(), ADMIN)
                    ? ADMIN_TOKEN : Objects.equals(userDetails.getRole(), PRODUCER)
                    ? PRODUCER_TOKEN : USER_TOKEN);
        }
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<?> register(String username, String password,String firstName, String lastName, String phoneNumber, MultipartFile image) {
        if (repository.existsByUsername(username)) {
            return new ResponseEntity<>("User Already Exists", HttpStatus.BAD_REQUEST);
        }
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .firstName(firstName)
                .lastName(lastName)
                .phone(phoneNumber)
                .profileLink(UUID.randomUUID().toString())
                .isActive(Boolean.TRUE)
                .role(Role.USER)
                .build();
        repository.save(user);
        if(Objects.nonNull(image)){
            FileSaveStatus status = fileService.saveFile(image, "profile", user.getId().toString(), "image", user.getId(), null);
            if(Objects.equals(status.getIsSuccess(), true) && Objects.nonNull(status.getId())){
                user.setFileId(status.getId());
                repository.save(user);
            }
        }
        String jwtToken = tokenService.generateToken(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                user, null, user.getAuthorities()
        ));
        saveUserToken(user, jwtToken);
        return ResponseEntity.ok(new TokenResponse(jwtToken));
    }

    @Override
    public ResponseEntity<?> authenticate(String username, String password) throws IllegalAccessException {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        username,
                        password
                )
        );
        User user = repository.findByUsername(username).orElseThrow();
        if(!passwordEncoder.matches(password, user.getPassword())){
            throw new IllegalAccessException();
        }
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                user,
                null,
                user.getAuthorities()
        ));
        var jwtToken = tokenService.generateToken(user);
        revokeAllUserTokens(user);
        saveUserToken(user, jwtToken);
        return ResponseEntity.ok(new TokenResponse(jwtToken));
    }

//    @Override
//    public ResponseEntity<?> update(String firstName, String lastName, String phoneNumber, MultipartFile image) {
//        User user = repository.findByUsername(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new UsernameNotFoundException("User not found"));
//        user.setFirstName(firstName);
//        user.setLastName(lastName);
//        user.setPhone(phoneNumber);
//        if (Objects.nonNull(image)) {
//            FileSaveStatus status = fileService.saveFile(image, "profile", user.getId().toString(), "image", user.getId(), null);
//            if(Objects.equals(status.getIsSuccess(), true) && Objects.nonNull(status.getId())){
//                user.setFileId(status.getId());
//            }
//        }
//        repository.save(user);
//        return new ResponseEntity<>("Updated", HttpStatus.OK);
//    }

    @Override
    public ResponseEntity<?> getInstructors() {
       return new ResponseEntity<>(
               jdbcTemplate.queryForList("SELECT " +
               "CONCAT(first_name, ' ', last_name) AS 'name', " +
               "designation, " +
               "profile_link AS 'profile' " +
               "FROM users " +
               "WHERE role = '"+ PRODUCER +"'"), HttpStatus.OK);
    }

    @Override
    public Integer getUserByLink(String profileLink) {
        return jdbcTemplate.queryForObject("SELECT id FROM users WHERE profile_link = ?", Integer.class, profileLink);
    }

    @Override
    public void getMyImage(HttpServletResponse response) {
        try {
            Integer fileId = jdbcTemplate.queryForObject("SELECT file_id FROM users WHERE username = ?", Integer.class, currentUsername());
            if(Objects.nonNull(fileId)){
                fileService.getFile(fileId, response);
            }
        } catch (Exception ignored){}
    }

    @Override
    public ResponseEntity<?> myProfile() {
        return ResponseEntity.ok(this.getProfile("username", currentUsername()));
    }

    private Map<String, Object> getProfile(String source, String value){
        String sql =
                "SELECT " +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'name', " +
                "u.designation, " +
                "u.profile_link AS 'profile', " +
                "ud.about AS 'about', " +
                "ud.education AS 'education', " +
                "ud.experience AS 'experience', " +

                "ud.linkedin AS 'linkedin', " +
                "ud.facebook AS 'facebook', " +
                "ud.github AS 'github', " +
                "ud.personal_link AS 'otherLink', " +
                "ud.personal_link_thumbnail AS 'otherThumb' " +
                "FROM users u " +
                "LEFT JOIN user_details ud ON ud.user_id = u.id " +
                "WHERE u."+source+" = ?";
        return jdbcTemplate.queryForMap(sql, value);
    }

    @Override
    public ResponseEntity<?> getProfile(String profileLink, HttpServletResponse response) {
        return ResponseEntity.ok(this.getProfile("profile_link", profileLink));
    }

    @Override
    public ResponseEntity<?> update(String source, String value, MultipartFile image) {
        Integer currentUser = currentUserId();
        if(isValidString(source) && currentUser > 0){
            if(source.equals("image")){

            } else if(source.equals("clearImage")){

            } else if(Arrays.asList("about", "education", "experience").contains(source)){

                int updated = jdbcTemplate.update("UPDATE `user_details` SET `"+source+"` = ? WHERE user_id = ? ",value, currentUser);
                if(updated == 0){
                    jdbcTemplate.update("INSERT `user_details` (`user_id`, `"+source+"`)  VALUES (?, ?)", currentUser, value);
                }
            }else if(source.equals("designation")){
                int updated = jdbcTemplate.update("UPDATE `users` SET `designation` = ? WHERE id = ? ",value, currentUser);
            } else {
                return badRequest();
            }
            return Utils.success("",null);
        }
        return badRequest();
    }

    @Override
    public ResponseEntity<?> updateLinks(String facebook, String linkedin, String github, String other) {
        String sql = "UPDATE user_details SET linkedin = ?, facebook = ?, github = ?, personal_link = ? WHERE user_id = ?";
        int updateCount = jdbcTemplate.update(sql, linkedin, facebook, github, other, currentUserId());
        return updateCount > 0 ? ResponseEntity.ok("Updated"): Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> updateImage(MultipartFile image) {
        User user = repository.findByUsername(currentUsername()).orElse(null);
        if(Objects.nonNull(user)){
            FileSaveStatus status = fileService.saveFile(image, "profile", user.getId().toString(), "image", user.getId(), null);
            if(Objects.equals(status.getIsSuccess(), true) && Objects.nonNull(status.getId())){
                user.setFileId(status.getId());
                repository.save(user);
            }
            return new ResponseEntity<>(HttpStatus.OK);

        }
        return Utils.unauthorized();
    }

    @Override
    public ResponseEntity<?> verifyPassword(String password) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        currentUsername(),
                        password
                )
        );
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Override
    public ResponseEntity<?> changePassword(String password, Boolean resetTokens) {
        User user = repository.findByUsername(currentUsername()).orElse(null);
        if(Objects.nonNull(user)){
            user.setPassword(passwordEncoder.encode(password));
            repository.save(user);
            if(resetTokens){
                jdbcTemplate.update("DELETE FROM token WHERE user_id = ?", user.getId());
                SecurityContextHolder.clearContext();
            }
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return Utils.unauthorized();
    }

    @Override
    public ResponseEntity<?> forgotPasswordRequestOTP(String email) {
        try{
            if(repository.existsByUsername(email)){
                String otp = Utils.generateOTP();
                UserOTP userOTP = otpRepository.findFirstByUsernameAndOtpSource(email, OTPSource.FORGOT_PASSWORD).orElse(new UserOTP(email, OTPSource.FORGOT_PASSWORD));
                userOTP.setOtp(otp);
                userOTP.setCreatedAt(new Date());
                userOTP.setAccessToken(null);
                otpRepository.save(userOTP);
                emailService.sendEmail(email,
                        "Reset Password",
                        "Dear User,\n\n" +
                                "You have requested to access your account using a one-time password (OTP).\n" +
                                "Your OTP is "+otp+".\n" +
                                "Please enter this code on the website to verify your identity and proceed with your request.\n\n" +
                                "If you did not request an OTP, please ignore this email or contact our support team.\n\n" +
                                "Thank you for using our service.",
                        null);
                return Utils.success("OTP Sent", null);
            }
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> forgotPasswordValidateOTP(String email, String otp) {
        try{
            UserOTP userOTP = otpRepository.findFirstByUsernameAndOtpSourceAndOtp(email, OTPSource.FORGOT_PASSWORD, otp).orElse(null);
            if(Objects.nonNull(userOTP)){
                userOTP.setAccessToken(UUID.randomUUID().toString());
                otpRepository.save(userOTP);
                return success("OTP Validated", userOTP.getAccessToken());
            }
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
        }
        return Utils.badRequest();
    }

    @Override
    public ResponseEntity<?> forgotPasswordSetNewPassword(String email, String password, String token) {
        try{
            UserOTP userOTP = otpRepository.findFirstByUsernameAndOtpSourceAndAccessToken(email, OTPSource.FORGOT_PASSWORD, token).orElse(null);
            if(Objects.nonNull(userOTP)){
                User user = repository.findByUsername(userOTP.getUsername()).orElseThrow();
                user.setPassword(passwordEncoder.encode(password));
                repository.save(user);
                otpRepository.delete(userOTP);
                return success("Password Reset", null);
            }
        } catch (Exception e){
            log.error(e.getMessage(), e.getCause());
        }
        return Utils.badRequest();
    }

    @Override
    public void getProfileImage(String profileLink, HttpServletResponse response) {
        try {
            Integer fileId = jdbcTemplate.queryForObject("SELECT file_id FROM users WHERE profile_link = ?", Integer.class, profileLink);
            if(Objects.nonNull(fileId)){
                fileService.getFile(fileId, response);
            }
        } catch (Exception ignored){}

    }


    private void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(User user) {
//        var validUserTokens = tokenRepository.findAllValidTokenByUser(user.getId());
//        if (validUserTokens.isEmpty())
//            return;
//        validUserTokens.forEach(token -> {
//            token.setExpired(true);
//            token.setRevoked(true);
//        });
//        tokenRepository.saveAll(validUserTokens);
    }
}
