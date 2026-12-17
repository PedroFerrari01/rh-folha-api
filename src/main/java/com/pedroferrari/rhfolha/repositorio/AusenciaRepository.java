package com.pedroferrari.rhfolha.repositorio;

import com.pedroferrari.rhfolha.dominio.Ausencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AusenciaRepository extends JpaRepository<Ausencia, Long> {

    List<Ausencia> findByFuncionarioIdOrderByDataInicioDesc(Long funcionarioId);

    List<Ausencia> findAllByOrderByDataInicioDesc();
}
