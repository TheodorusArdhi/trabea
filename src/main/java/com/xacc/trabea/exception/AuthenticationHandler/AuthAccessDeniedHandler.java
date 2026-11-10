package com.xacc.trabea.exception.AuthenticationHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuthAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper ;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setHeader("Content-Type", "application/json");
        response.setStatus(403);

        Map<String, String> errorResponse = Map.of(
                "message", accessDeniedException.getLocalizedMessage()
        );

        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
//        response.getWriter().write(errorResponse.size());
        response.getWriter().flush();
    }
}
