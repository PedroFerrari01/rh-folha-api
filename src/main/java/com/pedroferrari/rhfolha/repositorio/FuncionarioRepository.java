package com.pedroferrari.rhfolha.repositorio;

import com.pedroferrari.rhfolha.dominio.Funcionario;
import com.pedroferrari.rhfolha.web.dto.FuncionariosPorDepartamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    boolean existsByCargoId(Long cargoId);

    boolean existsByDepartamentoId(Long departamentoId);

    List<Funcionario> findByAtivoTrueOrderByNome();

    @Query("""
            select f from Funcionario f
            where (:somenteAtivos = false or f.ativo = true)
              and (:departamentoId is null or f.departamento.id = :departamentoId)
            """)
    Page<Funcionario> buscar(@Param("somenteAtivos") boolean somenteAtivos,
                             @Param("departamentoId") Long departamentoId,
                             Pageable pageable);

    @Query("""
            select new com.pedroferrari.rhfolha.web.dto.FuncionariosPorDepartamento(d.nome, count(f))
            from Funcionario f join f.departamento d
            where f.ativo = true
            group by d.nome
            order by count(f) desc, d.nome
            """)
    List<FuncionariosPorDepartamento> contarAtivosPorDepartamento();
}
