package com.pedroferrari.rhfolha.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CargoRequest(
        @NotBlank @Size(max = 80) String nome,
        @NotNull @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal salarioBase) {
}
