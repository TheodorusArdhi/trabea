package com.xacc.trabea.exception.AuthenticationHandler;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthEntryPointHandler implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException, ServletException {
        response.setHeader("Content-Type", "application/json");
        response.setStatus(401);

        Map<String, String> errorResponse = Map.of(
                "message", "Unauthorized request header"
        );

        log.warn("Akses tanpa autentikasi (401 Unauthorized) pada URI [{}]: {}", request.getRequestURI(), authException.getMessage());
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
//        response.getWriter().write(errorResponse.size());
        response.getWriter().flush();
    }


}