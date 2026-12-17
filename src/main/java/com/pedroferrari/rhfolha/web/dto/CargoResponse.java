package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.Cargo;

import java.math.BigDecimal;

public record CargoResponse(Long id, String nome, BigDecimal salarioBase) {

    public static CargoResponse de(Cargo c) {
        return new CargoResponse(c.getId(), c.getNome(), c.getSalarioBase());
    }
}
