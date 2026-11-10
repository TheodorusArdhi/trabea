package com.xacc.trabea.Auth.dto;

public record AuthTokenResponse(
        String username,
        String activeRole,
        String token
) {}
