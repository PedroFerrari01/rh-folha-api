package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.calculo.CalculadoraFolha;
import com.pedroferrari.rhfolha.dominio.FolhaPagamento;
import com.pedroferrari.rhfolha.dominio.Funcionario;
import com.pedroferrari.rhfolha.repositorio.FolhaPagamentoRepository;
import com.pedroferrari.rhfolha.repositorio.FuncionarioRepository;
import com.pedroferrari.rhfolha.web.dto.HoleriteResponse;
import com.pedroferrari.rhfolha.web.dto.ResultadoGeracaoFolha;
import com.pedroferrari.rhfolha.web.erro.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class FolhaService {

    private final FolhaPagamentoRepository folhas;
    private final FuncionarioRepository funcionarios;
    private final Clock relogio;

    public FolhaService(FolhaPagamentoRepository folhas, FuncionarioRepository funcionarios, Clock relogio) {
        this.folhas = folhas;
        this.funcionarios = funcionarios;
        this.relogio = relogio;
    }

    /**
     * Gera a folha do mês para todos os funcionários ativos. Regras:
     * quem já tem folha naquele mês é pulado (também há constraint única no banco) e
     * quem foi admitido depois do fim do mês não entra.
     */
    public ResultadoGeracaoFolha gerar(String mes, BigDecimal valeAlimentacao) {
        BigDecimal va = valeAlimentacao != null ? valeAlimentacao : BigDecimal.ZERO.setScale(2);
        YearMonth referencia = YearMonth.parse(mes);

        List<HoleriteResponse> geradas = new ArrayList<>();
        int jaExistentes = 0;
        int admitidosDepois = 0;

        for (Funcionario f : funcionarios.findByAtivoTrueOrderByNome()) {
            if (f.getDataAdmissao().isAfter(referencia.atEndOfMonth())) {
                admitidosDepois++;
            } else if (folhas.existsByFuncionarioIdAndMesReferencia(f.getId(), mes)) {
                jaExistentes++;
            } else {
                geradas.add(HoleriteResponse.de(folhas.save(calcular(f, mes, va))));
            }
        }
        return new ResultadoGeracaoFolha(mes, geradas.size(), jaExistentes, admitidosDepois, geradas);
    }

    @Transactional(readOnly = true)
    public List<FolhaPagamento> listarDoMes(String mes) {
        return folhas.findByMesReferenciaOrderByFuncionarioNome(mes);
    }

    @Transactional(readOnly = true)
    public FolhaPagamento buscar(Long id) {
        return folhas.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Holerite", id));
    }

    private FolhaPagamento calcular(Funcionario f, String mes, BigDecimal va) {
        BigDecimal bruto = f.getSalario();
        BigDecimal inss = CalculadoraFolha.calcularInss(bruto);
        BigDecimal irrf = CalculadoraFolha.calcularIrrf(bruto.subtract(inss));
        BigDecimal vt = CalculadoraFolha.calcularDescontoVt(bruto);
        BigDecimal liquido = bruto.subtract(inss).subtract(irrf).subtract(vt).add(va);
        return new FolhaPagamento(f, mes, bruto, inss, irrf, vt, va, liquido, LocalDateTime.now(relogio));
    }
}
