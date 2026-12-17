package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.FolhaService;
import com.pedroferrari.rhfolha.web.dto.GerarFolhaRequest;
import com.pedroferrari.rhfolha.web.dto.HoleriteResponse;
import com.pedroferrari.rhfolha.web.dto.ResultadoGeracaoFolha;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/folhas")
@Tag(name = "Folha de pagamento")
@Validated
public class FolhaController {

    private final FolhaService servico;

    public FolhaController(FolhaService servico) {
        this.servico = servico;
    }

    @PostMapping
    @Operation(summary = "Gera a folha do mês para todos os funcionários ativos (INSS, IRRF e VT calculados)")
    public ResponseEntity<ResultadoGeracaoFolha> gerar(@Valid @RequestBody GerarFolhaRequest dados) {
        return ResponseEntity.status(201).body(servico.gerar(dados.mes(), dados.valeAlimentacao()));
    }

    @GetMapping
    @Operation(summary = "Lista os holerites de um mês")
    public List<HoleriteResponse> listar(
            @RequestParam @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "deve estar no formato AAAA-MM") String mes) {
        return servico.listarDoMes(mes).stream().map(HoleriteResponse::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Holerite detalhado")
    public HoleriteResponse holerite(@PathVariable Long id) {
        return HoleriteResponse.de(servico.buscar(id));
    }
}
