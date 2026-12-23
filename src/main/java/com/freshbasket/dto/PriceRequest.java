package com.freshbasket.dto;

import jakarta.validation.constraints.*;

public record PriceRequest(@Min(1) @Max(10000) int price) {}
