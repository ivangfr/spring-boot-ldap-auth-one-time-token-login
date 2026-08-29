package com.ivanfranchin.moviesapp.email;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = OneTimeTokenEmailService.class)
class OneTimeTokenEmailServiceTest {

    @MockitoBean
    private EmailService emailService;

    @Autowired
    private OneTimeTokenEmailService oneTimeTokenEmailService;

    @Test
    void sendMagicLinkEmailBuildsRecipientFromDomainAndDelegatesToEmailService() {
        String magicLink = "http://localhost:8080/login/ott?token=ABC123";

        oneTimeTokenEmailService.sendMagicLinkEmail("alice", magicLink);

        verify(emailService).sendEmail(
                "alice@mycompany.com",
                "Your One Time Token for Movies App",
                "Use the following link to sign in: " + magicLink);
    }

    @Test
    void sendMagicLinkEmailUsesConfiguredEmailDomain() {
        oneTimeTokenEmailService.sendMagicLinkEmail("bob", "http://localhost:8080/login/ott?token=XYZ");

        verify(emailService).sendEmail(
                eq("bob@mycompany.com"),
                anyString(),
                anyString());
    }
}
