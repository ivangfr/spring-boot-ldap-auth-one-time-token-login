package com.ivanfranchin.moviesapp.security;

import com.ivanfranchin.moviesapp.email.OneTimeTokenEmailService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.web.authentication.ott.OneTimeTokenGenerationSuccessHandler;
import org.springframework.security.web.util.UrlUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
@Component
public class MyOneTimeTokenGenerationSuccessHandler implements OneTimeTokenGenerationSuccessHandler {

    private final OneTimeTokenEmailService oneTimeTokenEmailService;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, OneTimeToken oneTimeToken) throws IOException {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromUriString(UrlUtils.buildFullRequestUrl(request))
                    .replacePath(request.getContextPath())
                    .replaceQuery(null)
                    .fragment(null)
                    .path("/login/ott")
                    .queryParam("token", oneTimeToken.getTokenValue());

            String magicLink = builder.toUriString();
            oneTimeTokenEmailService.sendMagicLinkEmail(oneTimeToken.getUsername(), magicLink);

            response.sendRedirect("/check-email");
        } catch (Exception e) {
            log.error("Failed to generate and send one-time token magic link", e);
            response.sendRedirect("/login?error");
        }
    }
}
