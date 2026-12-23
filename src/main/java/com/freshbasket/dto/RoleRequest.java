package com.freshbasket.dto;

import com.freshbasket.model.Role;
import jakarta.validation.constraints.*;

public record RoleRequest(@NotBlank String email, @NotNull Role role) {}
