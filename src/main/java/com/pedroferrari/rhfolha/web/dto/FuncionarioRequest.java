package com.pedroferrari.rhfolha.web.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Se o salário não for informado, vale o salário base do cargo. */
public record FuncionarioRequest(
        @NotBlank @Size(max = 120) String nome,
        @NotBlank @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "deve estar no formato 000.000.000-00") String cpf,
        @NotNull @PastOrPresent LocalDate dataAdmissao,
        @NotNull Long cargoId,
        @NotNull Long departamentoId,
        @DecimalMin("0.01") @Digits(integer = 8, fraction = 2) BigDecimal salario) {
}
