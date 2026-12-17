package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.dominio.Cargo;
import com.pedroferrari.rhfolha.dominio.Departamento;
import com.pedroferrari.rhfolha.dominio.Funcionario;
import com.pedroferrari.rhfolha.repositorio.FuncionarioRepository;
import com.pedroferrari.rhfolha.web.dto.FuncionarioRequest;
import com.pedroferrari.rhfolha.web.erro.ConflitoException;
import com.pedroferrari.rhfolha.web.erro.RecursoNaoEncontradoException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FuncionarioService {

    private final FuncionarioRepository funcionarios;
    private final CargoService cargos;
    private final DepartamentoService departamentos;

    public FuncionarioService(FuncionarioRepository funcionarios, CargoService cargos, DepartamentoService departamentos) {
        this.funcionarios = funcionarios;
        this.cargos = cargos;
        this.departamentos = departamentos;
    }

    @Transactional(readOnly = true)
    public Page<Funcionario> listar(boolean somenteAtivos, Long departamentoId, Pageable pagina) {
        return funcionarios.buscar(somenteAtivos, departamentoId, pagina);
    }

    @Transactional(readOnly = true)
    public Funcionario buscar(Long id) {
        return funcionarios.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário", id));
    }

    public Funcionario criar(FuncionarioRequest dados) {
        if (funcionarios.existsByCpf(dados.cpf())) {
            throw new ConflitoException("Já existe um funcionário com esse CPF.");
        }
        Cargo cargo = cargos.buscar(dados.cargoId());
        Departamento departamento = departamentos.buscar(dados.departamentoId());
        var salario = dados.salario() != null ? dados.salario() : cargo.getSalarioBase();
        return funcionarios.save(new Funcionario(dados.nome(), dados.cpf(), dados.dataAdmissao(), cargo, departamento, salario));
    }

    public Funcionario atualizar(Long id, FuncionarioRequest dados) {
        Funcionario f = buscar(id);
        if (funcionarios.existsByCpfAndIdNot(dados.cpf(), id)) {
            throw new ConflitoException("Já existe um funcionário com esse CPF.");
        }
        Cargo cargo = cargos.buscar(dados.cargoId());
        f.setNome(dados.nome());
        f.setCpf(dados.cpf());
        f.setDataAdmissao(dados.dataAdmissao());
        f.setCargo(cargo);
        f.setDepartamento(departamentos.buscar(dados.departamentoId()));
        f.setSalario(dados.salario() != null ? dados.salario() : cargo.getSalarioBase());
        return f;
    }

    /** Desativar não apaga: o histórico de folhas e ausências continua. */
    public Funcionario definirAtivo(Long id, boolean ativo) {
        Funcionario f = buscar(id);
        f.setAtivo(ativo);
        return f;
    }
}
