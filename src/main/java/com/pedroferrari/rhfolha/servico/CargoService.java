package com.pedroferrari.rhfolha.servico;

import com.pedroferrari.rhfolha.dominio.Cargo;
import com.pedroferrari.rhfolha.repositorio.CargoRepository;
import com.pedroferrari.rhfolha.repositorio.FuncionarioRepository;
import com.pedroferrari.rhfolha.web.dto.CargoRequest;
import com.pedroferrari.rhfolha.web.erro.ConflitoException;
import com.pedroferrari.rhfolha.web.erro.RecursoNaoEncontradoException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CargoService {

    private final CargoRepository cargos;
    private final FuncionarioRepository funcionarios;

    public CargoService(CargoRepository cargos, FuncionarioRepository funcionarios) {
        this.cargos = cargos;
        this.funcionarios = funcionarios;
    }

    @Transactional(readOnly = true)
    public List<Cargo> listar() {
        return cargos.findAll(Sort.by("nome"));
    }

    @Transactional(readOnly = true)
    public Cargo buscar(Long id) {
        return cargos.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cargo", id));
    }

    public Cargo criar(CargoRequest dados) {
        return cargos.save(new Cargo(dados.nome(), dados.salarioBase()));
    }

    public Cargo atualizar(Long id, CargoRequest dados) {
        Cargo c = buscar(id);
        c.setNome(dados.nome());
        c.setSalarioBase(dados.salarioBase());
        return c;
    }

    public void excluir(Long id) {
        Cargo c = buscar(id);
        if (funcionarios.existsByCargoId(id)) {
            throw new ConflitoException("O cargo tem funcionários e não pode ser excluído.");
        }
        cargos.delete(c);
    }
}
