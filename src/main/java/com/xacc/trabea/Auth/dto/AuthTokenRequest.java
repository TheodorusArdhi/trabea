package com.xacc.trabea.Auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record AuthTokenRequest(
        @NotBlank(message = "Work email wajib diisi")
        @JsonProperty("workEmail")
        String workEmail,

        @NotBlank(message = "Password wajib diisi")
        @JsonProperty("password")
        String password,

//        @NotBlank(message = "Role wajib dipilih")
        @JsonProperty("roleId")
        Integer roleId
) {}