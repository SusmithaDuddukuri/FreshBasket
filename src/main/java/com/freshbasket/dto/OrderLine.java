package com.freshbasket.dto;

import jakarta.validation.constraints.*;

public record OrderLine(@NotNull Long id, @Min(1) @Max(1000) int qty) {}
