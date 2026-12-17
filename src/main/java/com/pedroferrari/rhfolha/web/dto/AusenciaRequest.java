package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.TipoAusencia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AusenciaRequest(
        @NotNull Long funcionarioId,
        @NotNull TipoAusencia tipo,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate dataFim,
        @Size(max = 300) String observacao) {
}
