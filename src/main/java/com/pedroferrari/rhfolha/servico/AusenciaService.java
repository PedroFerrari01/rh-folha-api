package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.dominio.Ausencia;
import com.pedroferrari.rhfolha.dominio.Funcionario;
import com.pedroferrari.rhfolha.repositorio.AusenciaRepository;
import com.pedroferrari.rhfolha.web.dto.AusenciaRequest;
import com.pedroferrari.rhfolha.web.erro.RecursoNaoEncontradoException;
import com.pedroferrari.rhfolha.web.erro.RegraNegocioException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AusenciaService {

    private final AusenciaRepository ausencias;
    private final FuncionarioService funcionarios;

    public AusenciaService(AusenciaRepository ausencias, FuncionarioService funcionarios) {
        this.ausencias = ausencias;
        this.funcionarios = funcionarios;
    }

    @Transactional(readOnly = true)
    public List<Ausencia> listar(Long funcionarioId) {
        return funcionarioId == null
                ? ausencias.findAllByOrderByDataInicioDesc()
                : ausencias.findByFuncionarioIdOrderByDataInicioDesc(funcionarioId);
    }

    public Ausencia registrar(AusenciaRequest dados) {
        if (dados.dataFim().isBefore(dados.dataInicio())) {
            throw new RegraNegocioException("A data final não pode ser anterior à data inicial.");
        }
        Funcionario f = funcionarios.buscar(dados.funcionarioId());
        return ausencias.save(new Ausencia(f, dados.tipo(), dados.dataInicio(), dados.dataFim(), dados.observacao()));
    }

    public void excluir(Long id) {
        Ausencia a = ausencias.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Ausência", id));
        ausencias.delete(a);
    }
}
