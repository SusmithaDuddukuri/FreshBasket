package com.freshbasket.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull @Size(min = 6, max = 72) String password) {}
