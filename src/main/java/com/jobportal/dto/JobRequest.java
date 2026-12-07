package com.jobportal.dto;

import jakarta.validation.constraints.*;

public record JobRequest(
        @NotBlank String title,
        @NotBlank @Size(max = 4000) String description,
        @NotBlank String company,
        @NotBlank String location,
        @PositiveOrZero Double salary) {}
