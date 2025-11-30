package com.mindtrade.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserOTPRepository  extends JpaRepository<UserOTP, Integer> {
    Optional<UserOTP> findFirstByUsernameAndOtpSource(String email, OTPSource forgotPassword);

    Optional<UserOTP> findFirstByUsernameAndOtpSourceAndOtp(String email, OTPSource forgotPassword, String otp);

    Optional<UserOTP> findFirstByUsernameAndOtpSourceAndAccessToken(String email, OTPSource forgotPassword, String token);
}
