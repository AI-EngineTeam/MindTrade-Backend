package com.mindtrade.backend.email;

import java.util.List;

public interface EmailService {

    void sendEmail(String email, String subject, String body, List<Object> attachments);

}
