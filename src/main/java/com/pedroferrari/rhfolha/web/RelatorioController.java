package com.pedroferrari.rhfolha.web;

import com.pedroferrari.rhfolha.servico.RelatorioService;
import com.pedroferrari.rhfolha.web.dto.CustoPorDepartamento;
import com.pedroferrari.rhfolha.web.dto.FuncionariosPorDepartamento;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Pattern;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/relatorios")
@Tag(name = "Relatórios")
@Validated
public class RelatorioController {

    private final RelatorioService servico;

    public RelatorioController(RelatorioService servico) {
        this.servico = servico;
    }

    @GetMapping("/funcionarios-por-departamento")
    public List<FuncionariosPorDepartamento> funcionariosPorDepartamento() {
        return servico.funcionariosPorDepartamento();
    }

    @GetMapping("/custo-por-departamento")
    public List<CustoPorDepartamento> custoPorDepartamento(
            @RequestParam @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "deve estar no formato AAAA-MM") String mes) {
        return servico.custoPorDepartamento(mes);
    }
}
