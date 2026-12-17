package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.DepartamentoService;
import com.pedroferrari.rhfolha.web.dto.DepartamentoRequest;
import com.pedroferrari.rhfolha.web.dto.DepartamentoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/departamentos")
@Tag(name = "Departamentos")
public class DepartamentoController {

    private final DepartamentoService servico;

    public DepartamentoController(DepartamentoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<DepartamentoResponse> listar() {
        return servico.listar().stream().map(DepartamentoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public DepartamentoResponse buscar(@PathVariable Long id) {
        return DepartamentoResponse.de(servico.buscar(id));
    }

    @PostMapping
    public ResponseEntity<DepartamentoResponse> criar(@Valid @RequestBody DepartamentoRequest dados) {
        var criado = DepartamentoResponse.de(servico.criar(dados.nome()));
        return ResponseEntity.created(localizacao(criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    public DepartamentoResponse atualizar(@PathVariable Long id, @Valid @RequestBody DepartamentoRequest dados) {
        return DepartamentoResponse.de(servico.atualizar(id, dados.nome()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        servico.excluir(id);
        return ResponseEntity.noContent().build();
    }

    private static URI localizacao(Long id) {
        return ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(id).toUri();
    }
}
