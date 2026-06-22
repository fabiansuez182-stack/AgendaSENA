package com.sena.agendasena.repository;

import com.sena.agendasena.model.Ambiente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AmbienteRepository extends JpaRepository<Ambiente, Long> {
    // Para el endpoint de listar ambientes
    List<Ambiente> findByActivoTrue();
}