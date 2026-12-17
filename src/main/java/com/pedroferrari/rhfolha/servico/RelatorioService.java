package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.repositorio.FolhaPagamentoRepository;
import com.pedroferrari.rhfolha.repositorio.FuncionarioRepository;
import com.pedroferrari.rhfolha.web.dto.CustoPorDepartamento;
import com.pedroferrari.rhfolha.web.dto.FuncionariosPorDepartamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RelatorioService {

    private final FuncionarioRepository funcionarios;
    private final FolhaPagamentoRepository folhas;

    public RelatorioService(FuncionarioRepository funcionarios, FolhaPagamentoRepository folhas) {
        this.funcionarios = funcionarios;
        this.folhas = folhas;
    }

    public List<FuncionariosPorDepartamento> funcionariosPorDepartamento() {
        return funcionarios.contarAtivosPorDepartamento();
    }

    public List<CustoPorDepartamento> custoPorDepartamento(String mes) {
        return folhas.custoPorDepartamento(mes);
    }
}
