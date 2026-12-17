package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.FolhaPagamento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HoleriteResponse(Long id, Long funcionarioId, String funcionario, String cpf, String mes,
                               BigDecimal salarioBruto, BigDecimal descontoInss, BigDecimal descontoIrrf,
                               BigDecimal descontoVt, BigDecimal beneficioVa, BigDecimal salarioLiquido,
                               LocalDateTime geradoEm) {

    public static HoleriteResponse de(FolhaPagamento f) {
        return new HoleriteResponse(f.getId(), f.getFuncionario().getId(), f.getFuncionario().getNome(),
                f.getFuncionario().getCpf(), f.getMesReferencia(), f.getSalarioBruto(), f.getDescontoInss(),
                f.getDescontoIrrf(), f.getDescontoVt(), f.getBeneficioVa(), f.getSalarioLiquido(),
                f.getDataGeracao());
    }
}
