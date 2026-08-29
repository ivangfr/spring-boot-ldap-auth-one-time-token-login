package com.ivanfranchin.moviesapp.email;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;

@SpringBootTest(classes = EmailService.class)
class EmailServiceTest {

    @MockitoBean
    private JavaMailSender mailSender;

    @Autowired
    private EmailService emailService;

    @Test
    void sendEmailUsesConfiguredFromAddressAndForwardsToMailSender() {
        emailService.sendEmail("alice@mycompany.com", "Subject", "Body");

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(mailSender).send(captor.capture());

        SimpleMailMessage sent = captor.getValue();
        assertThat(sent.getFrom()).isEqualTo("noreply@moviesapp.com");
        assertThat(sent.getTo()).containsExactly("alice@mycompany.com");
        assertThat(sent.getSubject()).isEqualTo("Subject");
        assertThat(sent.getText()).isEqualTo("Body");
    }

    @Test
    void sendEmailSendsExactlyOneMessage() {
        emailService.sendEmail("bob@mycompany.com", "Hi", "Hello");

        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
