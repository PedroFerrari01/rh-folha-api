package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.dominio.Departamento;
import com.pedroferrari.rhfolha.repositorio.DepartamentoRepository;
import com.pedroferrari.rhfolha.repositorio.FuncionarioRepository;
import com.pedroferrari.rhfolha.web.erro.ConflitoException;
import com.pedroferrari.rhfolha.web.erro.RecursoNaoEncontradoException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartamentoService {

    private final DepartamentoRepository departamentos;
    private final FuncionarioRepository funcionarios;

    public DepartamentoService(DepartamentoRepository departamentos, FuncionarioRepository funcionarios) {
        this.departamentos = departamentos;
        this.funcionarios = funcionarios;
    }

    @Transactional(readOnly = true)
    public List<Departamento> listar() {
        return departamentos.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Departamento buscar(Long id) {
        return departamentos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Departamento", id));
    }

    public Departamento criar(String nome) {
        if (departamentos.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException("Já existe um departamento chamado \"" + nome + "\".");
        }
        return departamentos.save(new Departamento(nome));
    }

    public Departamento atualizar(Long id, String nome) {
        Departamento d = buscar(id);
        if (departamentos.existsByNomeIgnoreCaseAndIdNot(nome, id)) {
            throw new ConflitoException("Já existe um departamento chamado \"" + nome + "\".");
        }
        d.setNome(nome);
        return d;
    }

    public void excluir(Long id) {
        Departamento d = buscar(id);
        if (funcionarios.existsByDepartamentoId(id)) {
            throw new ConflitoException("O departamento tem funcionários e não pode ser excluído.");
        }
        departamentos.delete(d);
    }
}
