package com.pedroferrari.rhfolha.repositorio;

import com.pedroferrari.rhfolha.dominio.Cargo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CargoRepository extends JpaRepository<Cargo, Long> {
}
