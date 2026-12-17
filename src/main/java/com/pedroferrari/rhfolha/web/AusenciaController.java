package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.AusenciaService;
import com.pedroferrari.rhfolha.web.dto.AusenciaRequest;
import com.pedroferrari.rhfolha.web.dto.AusenciaResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/ausencias")
@Tag(name = "Férias e ausências")
public class AusenciaController {

    private final AusenciaService servico;

    public AusenciaController(AusenciaService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<AusenciaResponse> listar(@RequestParam(required = false) Long funcionarioId) {
        return servico.listar(funcionarioId).stream().map(AusenciaResponse::de).toList();
    }

    @PostMapping
    public ResponseEntity<AusenciaResponse> registrar(@Valid @RequestBody AusenciaRequest dados) {
        var criada = AusenciaResponse.de(servico.registrar(dados));
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(uri).body(criada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        servico.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
