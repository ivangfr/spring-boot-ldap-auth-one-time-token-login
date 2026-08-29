package com.ivanfranchin.moviesapp.security;

import com.ivanfranchin.moviesapp.email.OneTimeTokenEmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = MyOneTimeTokenGenerationSuccessHandler.class)
class MyOneTimeTokenGenerationSuccessHandlerTest {

    @MockitoBean
    private OneTimeTokenEmailService oneTimeTokenEmailService;

    @Autowired
    private MyOneTimeTokenGenerationSuccessHandler handler;

    @Test
    void handleBuildsMagicLinkAndRedirectsToCheckEmail() throws IOException {
        HttpServletRequest request = mockRequest();
        HttpServletResponse response = mock(HttpServletResponse.class);
        OneTimeToken oneTimeToken = mock(OneTimeToken.class);
        when(oneTimeToken.getUsername()).thenReturn("alice");
        when(oneTimeToken.getTokenValue()).thenReturn("ABC123");

        handler.handle(request, response, oneTimeToken);

        ArgumentCaptor<String> linkCaptor = ArgumentCaptor.forClass(String.class);
        verify(oneTimeTokenEmailService).sendMagicLinkEmail(eq("alice"), linkCaptor.capture());
        assertThat(linkCaptor.getValue()).isEqualTo("http://localhost:8080/login/ott?token=ABC123");

        verify(response).sendRedirect("/check-email");
    }

    @Test
    void handleRedirectsToLoginErrorWhenEmailSendingFails() throws IOException {
        HttpServletRequest request = mockRequest();
        HttpServletResponse response = mock(HttpServletResponse.class);
        OneTimeToken oneTimeToken = mock(OneTimeToken.class);
        when(oneTimeToken.getUsername()).thenReturn("alice");
        when(oneTimeToken.getTokenValue()).thenReturn("ABC123");

        doThrow(new RuntimeException("smtp down"))
                .when(oneTimeTokenEmailService).sendMagicLinkEmail(anyString(), anyString());

        assertThatCode(() -> handler.handle(request, response, oneTimeToken))
                .doesNotThrowAnyException();

        verify(response).sendRedirect("/login?error");
    }

    private HttpServletRequest mockRequest() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getScheme()).thenReturn("http");
        when(request.getServerName()).thenReturn("localhost");
        when(request.getServerPort()).thenReturn(8080);
        when(request.getRequestURI()).thenReturn("/login");
        when(request.getContextPath()).thenReturn("");
        when(request.getServletPath()).thenReturn("/login");
        when(request.getQueryString()).thenReturn(null);
        return request;
    }
}
