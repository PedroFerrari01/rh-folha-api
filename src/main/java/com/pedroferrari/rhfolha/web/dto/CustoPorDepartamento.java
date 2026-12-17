package com.pedroferrari.rhfolha.web.dto;

import java.math.BigDecimal;

public record CustoPorDepartamento(String departamento, BigDecimal totalLiquido) {

    public CustoPorDepartamento {
        if (totalLiquido == null) {
            totalLiquido = BigDecimal.ZERO.setScale(2);
        }
    }
}
