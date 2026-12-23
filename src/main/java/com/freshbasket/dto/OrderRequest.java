package com.freshbasket.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.Valid;
import java.util.List;

public record OrderRequest(
        @NotBlank String name,
        @Pattern(regexp = "[0-9]{10}") @NotNull String phone,
        @NotBlank @Size(max = 200) String address,
        @NotEmpty @Size(max = 50) List<@Valid OrderLine> lines) {}
