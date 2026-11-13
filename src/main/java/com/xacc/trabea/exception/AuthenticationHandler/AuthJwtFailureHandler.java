package com.xacc.trabea.exception.AuthenticationHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthJwtFailureHandler implements AuthenticationFailureHandler {

    private final ObjectMapper objectMapper;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException, ServletException {
        response.setHeader("Content-Type", "application/json");
        response.setStatus(401);

        Map<String, String> errorResponse = Map.of(
                "message", exception.getLocalizedMessage()
        );

        log.warn("Autentikasi JWT gagal (401) pada URI [{}]: {}", request.getRequestURI(), exception.getMessage());
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
//        response.getWriter().write(errorResponse.size());
        response.getWriter().flush();
    }
}
