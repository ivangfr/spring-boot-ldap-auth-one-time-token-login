package com.ivanfranchin.moviesapp.email;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OneTimeTokenEmailService {

    private final EmailService emailService;

    @Value("${movies-app.email.domain}")
    private String emailDomain;

    public void sendMagicLinkEmail(String username, String magicLink) {
        String email = "%s@%s".formatted(username, emailDomain);
        String subject = "Your One Time Token for Movies App";
        String body = "Use the following link to sign in: " + magicLink;
        emailService.sendEmail(email, subject, body);
    }
}
