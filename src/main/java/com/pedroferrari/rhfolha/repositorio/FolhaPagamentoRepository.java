package com.pedroferrari.rhfolha.repositorio;

import com.pedroferrari.rhfolha.dominio.FolhaPagamento;
import com.pedroferrari.rhfolha.web.dto.CustoPorDepartamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FolhaPagamentoRepository extends JpaRepository<FolhaPagamento, Long> {

    boolean existsByFuncionarioIdAndMesReferencia(Long funcionarioId, String mesReferencia);

    List<FolhaPagamento> findByMesReferenciaOrderByFuncionarioNome(String mesReferencia);

    @Query("""
            select new com.pedroferrari.rhfolha.web.dto.CustoPorDepartamento(d.nome, sum(fp.salarioLiquido))
            from Departamento d
              left join Funcionario f on f.departamento = d
              left join FolhaPagamento fp on fp.funcionario = f and fp.mesReferencia = :mes
            group by d.nome
            order by sum(fp.salarioLiquido) desc, d.nome
            """)
    List<CustoPorDepartamento> custoPorDepartamento(@Param("mes") String mes);
}
