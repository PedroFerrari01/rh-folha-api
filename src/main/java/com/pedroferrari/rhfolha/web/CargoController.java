package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.CargoService;
import com.pedroferrari.rhfolha.web.dto.CargoRequest;
import com.pedroferrari.rhfolha.web.dto.CargoResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/cargos")
@Tag(name = "Cargos")
public class CargoController {

    private final CargoService servico;

    public CargoController(CargoService servico) {
        this.servico = servico;
    }

    @GetMapping
    public List<CargoResponse> listar() {
        return servico.listar().stream().map(CargoResponse::de).toList();
    }

    @GetMapping("/{id}")
    public CargoResponse buscar(@PathVariable Long id) {
        return CargoResponse.de(servico.buscar(id));
    }

    @PostMapping
    public ResponseEntity<CargoResponse> criar(@Valid @RequestBody CargoRequest dados) {
        var criado = CargoResponse.de(servico.criar(dados));
        var uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(uri).body(criado);
    }

    @PutMapping("/{id}")
    public CargoResponse atualizar(@PathVariable Long id, @Valid @RequestBody CargoRequest dados) {
        return CargoResponse.de(servico.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        servico.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
