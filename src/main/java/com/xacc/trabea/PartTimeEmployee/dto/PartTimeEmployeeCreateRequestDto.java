package com.xacc.trabea.PartTimeEmployee.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

public record PartTimeEmployeeCreateRequestDto(
        @NotBlank(message = "First name tidak boleh kosong")
        @Size(max = 25, message = "First name maksimal 25 karakter")
        @JsonProperty("firstName")
        String firstName,

        @NotBlank(message = "Last name tidak boleh kosong")
        @Size(max = 50, message = "Last name maksimal 50 karakter")
        @JsonProperty("lastName")
        String lastName,

        @NotBlank(message = "Personal email tidak boleh kosong")
        @Email(message = "Format personal email tidak valid")
        @Size(max = 100, message = "Personal email maksimal 100 karakter")
        @JsonProperty("personalEmail")
        String personalEmail,

        @NotBlank(message = "Personal phone number tidak boleh kosong")
        @Size(max = 20, message = "Nomor telepon maksimal 20 karakter")
        @Pattern(regexp = "^[0-9]+$", message = "Nomor telepon hanya boleh berisi angka")
        @JsonProperty("personalPhoneNumber")
        String personalPhoneNumber,

        @NotBlank(message = "Last education tidak boleh kosong")
        @Size(max = 50, message = "Last education maksimal 50 karakter")
        @JsonProperty("lastEducation")
        String lastEducation,

        @Size(max = 50, message = "On going education maksimal 50 karakter")
        @JsonProperty("onGoingEducation")
        String onGoingEducation
) {}
