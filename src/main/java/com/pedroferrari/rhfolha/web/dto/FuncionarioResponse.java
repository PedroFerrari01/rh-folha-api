package com.pedroferrari.rhfolha.web.dto;

import com.pedroferrari.rhfolha.dominio.Funcionario;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FuncionarioResponse(Long id, String nome, String cpf, LocalDate dataAdmissao,
                                  Long cargoId, String cargo, Long departamentoId, String departamento,
                                  BigDecimal salario, boolean ativo) {

    public static FuncionarioResponse de(Funcionario f) {
        return new FuncionarioResponse(f.getId(), f.getNome(), f.getCpf(), f.getDataAdmissao(),
                f.getCargo().getId(), f.getCargo().getNome(),
                f.getDepartamento().getId(), f.getDepartamento().getNome(),
                f.getSalario(), f.isAtivo());
    }
}
