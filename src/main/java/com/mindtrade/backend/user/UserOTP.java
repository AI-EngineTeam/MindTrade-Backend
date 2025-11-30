package com.mindtrade.backend.user;

import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@Entity
@Builder
@Table(name = "otp")
@AllArgsConstructor
@NoArgsConstructor
public class UserOTP {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    Integer id;
    String username; // Email
    Date createdAt;
    String otp;
    String accessToken;
    @Enumerated(EnumType.STRING)
    OTPSource otpSource;

    public UserOTP(String username, OTPSource otpSource) {
        this.username = username;
        this.otpSource = otpSource;
    }
}
