package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.Departamento;

public record DepartamentoResponse(Long id, String nome) {

    public static DepartamentoResponse de(Departamento d) {
        return new DepartamentoResponse(d.getId(), d.getNome());
    }
}
