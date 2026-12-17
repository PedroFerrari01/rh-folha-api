package com.pedroferrari.rhfolha.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/** Mês no formato AAAA-MM. O vale-alimentação é somado ao líquido de cada funcionário (padrão: zero). */
public record GerarFolhaRequest(
        @NotBlank @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "deve estar no formato AAAA-MM") String mes,
        @DecimalMin("0.00") @Digits(integer = 8, fraction = 2) BigDecimal valeAlimentacao) {
}
