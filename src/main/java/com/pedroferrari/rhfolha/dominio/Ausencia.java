package com.pedroferrari.rhfolha.dominio;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Ausencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TipoAusencia tipo;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    @Column(length = 300)
    private String observacao;

    protected Ausencia() {
    }

    public Ausencia(Funcionario funcionario, TipoAusencia tipo, LocalDate dataInicio, LocalDate dataFim, String observacao) {
        this.funcionario = funcionario;
        this.tipo = tipo;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.observacao = observacao;
    }

    /** Quantidade de dias do período, contando o primeiro e o último. */
    public long getDias() {
        return ChronoUnit.DAYS.between(dataInicio, dataFim) + 1;
    }

    public Long getId() { return id; }
    public Funcionario getFuncionario() { return funcionario; }
    public TipoAusencia getTipo() { return tipo; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public String getObservacao() { return observacao; }
}
