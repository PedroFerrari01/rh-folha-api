package com.pedroferrari.rhfolha.dominio;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "folha_pagamento")
public class FolhaPagamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @Column(name = "mes_referencia", nullable = false, length = 7)
    private String mesReferencia;

    @Column(name = "salario_bruto", nullable = false, precision = 10, scale = 2)
    private BigDecimal salarioBruto;

    @Column(name = "desconto_inss", nullable = false, precision = 10, scale = 2)
    private BigDecimal descontoInss;

    @Column(name = "desconto_irrf", nullable = false, precision = 10, scale = 2)
    private BigDecimal descontoIrrf;

    @Column(name = "desconto_vt", nullable = false, precision = 10, scale = 2)
    private BigDecimal descontoVt;

    @Column(name = "beneficio_va", nullable = false, precision = 10, scale = 2)
    private BigDecimal beneficioVa;

    @Column(name = "salario_liquido", nullable = false, precision = 10, scale = 2)
    private BigDecimal salarioLiquido;

    @Column(name = "data_geracao", nullable = false)
    private LocalDateTime dataGeracao;

    protected FolhaPagamento() {
    }

    public FolhaPagamento(Funcionario funcionario, String mesReferencia, BigDecimal salarioBruto,
                          BigDecimal descontoInss, BigDecimal descontoIrrf, BigDecimal descontoVt,
                          BigDecimal beneficioVa, BigDecimal salarioLiquido, LocalDateTime dataGeracao) {
        this.funcionario = funcionario;
        this.mesReferencia = mesReferencia;
        this.salarioBruto = salarioBruto;
        this.descontoInss = descontoInss;
        this.descontoIrrf = descontoIrrf;
        this.descontoVt = descontoVt;
        this.beneficioVa = beneficioVa;
        this.salarioLiquido = salarioLiquido;
        this.dataGeracao = dataGeracao;
    }

    public Long getId() { return id; }
    public Funcionario getFuncionario() { return funcionario; }
    public String getMesReferencia() { return mesReferencia; }
    public BigDecimal getSalarioBruto() { return salarioBruto; }
    public BigDecimal getDescontoInss() { return descontoInss; }
    public BigDecimal getDescontoIrrf() { return descontoIrrf; }
    public BigDecimal getDescontoVt() { return descontoVt; }
    public BigDecimal getBeneficioVa() { return beneficioVa; }
    public BigDecimal getSalarioLiquido() { return salarioLiquido; }
    public LocalDateTime getDataGeracao() { return dataGeracao; }
}
