package com.sena.agendasena.repository;

import com.sena.agendasena.model.EstadoReserva;
import com.sena.agendasena.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // REGLA 1: Cuenta solapamientos usando convenciones de nombres de Spring Data
    long countByAmbienteIdAndEstadoAndInicioLessThanAndFinGreaterThan(
            Long ambienteId, EstadoReserva estado, LocalDateTime fin, LocalDateTime inicio);

    // REGLA 5: Cuenta reservas de un instructor en el mismo día
    long countByNombreInstructorAndEstadoAndInicioGreaterThanEqualAndInicioLessThanEqual(
            String nombreInstructor, EstadoReserva estado, LocalDateTime inicioDia, LocalDateTime finDia);

    // Endpoint: Listar reservas de un ambiente en una fecha
    List<Reserva> findByAmbienteIdAndEstadoAndInicioGreaterThanEqualAndInicioLessThanEqual(
            Long ambienteId, EstadoReserva estado, LocalDateTime inicioDia, LocalDateTime finDia);

    // Reporte de ocupación del día
    List<Reserva> findByInicioGreaterThanEqualAndInicioLessThanEqual(
            LocalDateTime inicioDia, LocalDateTime finDia);
}