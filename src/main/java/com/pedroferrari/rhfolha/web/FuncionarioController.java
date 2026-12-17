package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.FuncionarioService;
import com.pedroferrari.rhfolha.web.dto.FuncionarioRequest;
import com.pedroferrari.rhfolha.web.dto.FuncionarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/funcionarios")
@Tag(name = "Funcionários")
public class FuncionarioController {

    private static final int TAMANHO_MAXIMO = 100;

    private final FuncionarioService servico;

    public FuncionarioController(FuncionarioService servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista funcionários com paginação, filtro de ativos e de departamento")
    public PagedModel<FuncionarioResponse> listar(
            @RequestParam(defaultValue = "false") boolean somenteAtivos,
            @RequestParam(required = false) Long departamentoId,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "20") int tamanho) {
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.clamp(tamanho, 1, TAMANHO_MAXIMO), Sort.by("nome"));
        return new PagedModel<>(servico.listar(somenteAtivos, departamentoId, pageable).map(FuncionarioResponse::de));
    }

    @GetMapping("/{id}")
    public FuncionarioResponse buscar(@PathVariable Long id) {
        return FuncionarioResponse.de(servico.buscar(id));
    }

    @PostMapping
    public ResponseEntity<FuncionarioResponse> criar(@Valid @RequestBody FuncionarioRequest dados) {
        var criado = FuncionarioResponse.de(servico.criar(dados));
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PutMapping("/{id}")
    public FuncionarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody FuncionarioRequest dados) {
        return FuncionarioResponse.de(servico.atualizar(id, dados));
    }

    @PatchMapping("/{id}/desativar")
    @Operation(summary = "Desativa o funcionário sem apagar o histórico")
    public FuncionarioResponse desativar(@PathVariable Long id) {
        return FuncionarioResponse.de(servico.definirAtivo(id, false));
    }

    @PatchMapping("/{id}/ativar")
    public FuncionarioResponse ativar(@PathVariable Long id) {
        return FuncionarioResponse.de(servico.definirAtivo(id, true));
    }
}
