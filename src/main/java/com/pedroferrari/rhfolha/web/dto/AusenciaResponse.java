package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.Ausencia;
import com.pedroferrari.rhfolha.dominio.TipoAusencia;

import java.time.LocalDate;

public record AusenciaResponse(Long id, Long funcionarioId, String funcionario, TipoAusencia tipo,
                               LocalDate dataInicio, LocalDate dataFim, long dias, String observacao) {

    public static AusenciaResponse de(Ausencia a) {
        return new AusenciaResponse(a.getId(), a.getFuncionario().getId(), a.getFuncionario().getNome(),
                a.getTipo(), a.getDataInicio(), a.getDataFim(), a.getDias(), a.getObservacao());
    }
}
