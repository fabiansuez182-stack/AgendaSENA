package com.sena.agendasena.service;

import com.sena.agendasena.exception.BadRequestException;
import com.sena.agendasena.exception.ConflictException;
import com.sena.agendasena.model.Ambiente;
import com.sena.agendasena.model.EstadoReserva;
import com.sena.agendasena.model.Reserva;
import com.sena.agendasena.repository.AmbienteRepository;
import com.sena.agendasena.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AgendaService {

    private final AmbienteRepository ambienteRepository;
    private final ReservaRepository reservaRepository;

    public AgendaService(AmbienteRepository ambienteRepository, ReservaRepository reservaRepository) {
        this.ambienteRepository = ambienteRepository;
        this.reservaRepository = reservaRepository;
    }

    // --- MÉTODOS DE AMBIENTES ---
    public Ambiente registrarAmbiente(Ambiente ambiente) {
        return ambienteRepository.save(ambiente);
    }

    public List<Ambiente> listarAmbientes() {
        return ambienteRepository.findByActivoTrue();
    }

    // --- CREAR RESERVA (CON LAS 7 REGLAS DE NEGOCIO) ---
    public Reserva crearReserva(Reserva reserva) {
        // Buscar el ambiente asociado
        Ambiente ambiente = ambienteRepository.findById(reserva.getAmbiente().getId())
                .orElseThrow(() -> new BadRequestException("El ambiente especificado no existe."));

        // Regla 4: Ambientes inactivos
        if (!ambiente.getActivo()) {
            throw new BadRequestException("No se puede reservar un ambiente inactivo.");
        }

        // Validar que la fecha de inicio sea anterior a la fecha de fin
        if (!reserva.getInicio().isBefore(reserva.getFin())) {
            throw new BadRequestException("La fecha de inicio debe ser anterior a la fecha de fin.");
        }

        // Regla 7: No se reserva en el pasado
        if (!reserva.getInicio().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("La fecha de inicio debe ser posterior al momento actual.");
        }

        // Regla 2: Capacidad
        if (reserva.getNumeroAprendices() > ambiente.getCapacidad()) {
            throw new BadRequestException("El número de aprendices supera la capacidad máxima del ambiente (" + ambiente.getCapacidad() + ").");
        }

        // Regla 3: Horario institucional (6:00 a 22:00) y Duración (1 a 4 horas)
        LocalTime horaInicio = reserva.getInicio().toLocalTime();
        LocalTime horaFin = reserva.getFin().toLocalTime();

        if (horaInicio.isBefore(LocalTime.of(6, 0)) || horaFin.isAfter(LocalTime.of(22, 0))) {
            throw new BadRequestException("Las reservas solo pueden estar dentro del horario institucional (06:00 a 22:00).");
        }

        long horasDuracion = Duration.between(reserva.getInicio(), reserva.getFin()).toHours();
        if (horasDuracion < 1 || horasDuracion > 4) {
            throw new BadRequestException("La reserva debe tener una duración entre 1 y 4 horas.");
        }

        // Regla 5: Límite por instructor (Máximo 3 reservas ACTIVAS el mismo día)
        LocalDateTime inicioDia = reserva.getInicio().toLocalDate().atStartOfDay();
        LocalDateTime finDia = reserva.getInicio().toLocalDate().atTime(23, 59, 59);
        long reservasDelDia = reservaRepository.countByNombreInstructorAndEstadoAndInicioGreaterThanEqualAndInicioLessThanEqual(
                reserva.getNombreInstructor(), EstadoReserva.ACTIVA, inicioDia, finDia);
        if (reservasDelDia >= 3) {
            throw new ConflictException("El instructor ya tiene el límite de 3 reservas activas para este día.");
        }

        // REGLA 1 CORREGIDA: Sin cruces de horario (Solapamientos utilizando conteo numérico seguro)
        long solapamientos = reservaRepository.countByAmbienteIdAndEstadoAndInicioLessThanAndFinGreaterThan(
                ambiente.getId(), EstadoReserva.ACTIVA, reserva.getFin(), reserva.getInicio());
        if (solapamientos > 0) {
            throw new ConflictException("El ambiente ya se encuentra reservado en el rango de tiempo seleccionado.");
        }

        // Si supera todas las reglas, se guarda por defecto en estado ACTIVA
        reserva.setAmbiente(ambiente);
        reserva.setEstado(EstadoReserva.ACTIVA);
        return reservaRepository.save(reserva);
    }

    // --- REGLA 6: CANCELAR RESERVA ---
    public Reserva cancelarReserva(Long id) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("La reserva no existe."));

        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("La reserva ya se encuentra cancelada.");
        }

        // Verificar que falten al menos 2 horas para su inicio
        if (LocalDateTime.now().plusHours(2).isAfter(reserva.getInicio())) {
            throw new BadRequestException("Solo se puede cancelar con un mínimo de 2 horas de anticipación.");
        }

        reserva.setEstado(EstadoReserva.CANCELADA);
        return reservaRepository.save(reserva);
    }

    // --- CONSULTA: RESERVAS ACTIVAS DE UN AMBIENTE EN UNA FECHA ---
    public List<Reserva> listarReservasActivasPorAmbienteYFecha(Long ambienteId, LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(23, 59, 59);
        return reservaRepository.findByAmbienteIdAndEstadoAndInicioGreaterThanEqualAndInicioLessThanEqual(
                ambienteId, EstadoReserva.ACTIVA, inicioDia, finDia);
    }

    // --- CONSULTA CLAVE: AMBIENTES DISPONIBLES EN UN RANGO DE TIEMPO ---
    public List<Ambiente> listarAmbientesDisponibles(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio.isAfter(fin) || inicio.equals(fin)) {
            throw new BadRequestException("La fecha de inicio debe ser anterior a la fecha de fin.");
        }
        List<Ambiente> todosLosAmbientes = ambienteRepository.findByActivoTrue();
        List<Ambiente> disponibles = new ArrayList<>();

        for (Ambiente amb : todosLosAmbientes) {
            // Ajustado para usar de manera segura la consulta de conteo numérico
            long solapamientos = reservaRepository.countByAmbienteIdAndEstadoAndInicioLessThanAndFinGreaterThan(
                    amb.getId(), EstadoReserva.ACTIVA, fin, inicio);
            if (solapamientos == 0) {
                disponibles.add(amb);
            }
        }
        return disponibles;
    }

    // --- REPORTE DE OCUPACIÓN ---
    public List<Map<String, Object>> generarReporteOcupacion(LocalDate fecha) {
        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.atTime(23, 59, 59);

        List<Ambiente> ambientes = ambienteRepository.findAll();
        List<Reserva> reservasDelDia = reservaRepository.findByInicioGreaterThanEqualAndInicioLessThanEqual(inicioDia, finDia);
        List<Map<String, Object>> reporte = new ArrayList<>();

        for (Ambiente amb : ambientes) {
            long minutosReservados = 0;

            for (Reserva res : reservasDelDia) {
                if (res.getAmbiente().getId().equals(amb.getId()) && res.getEstado() == EstadoReserva.ACTIVA) {
                    Duration duracion = Duration.between(res.getInicio(), res.getFin());
                    minutosReservados += duracion.toMinutes();
                }
            }

            double horasReservadas = minutosReservados / 60.0;
            // El horario institucional consta de 16 horas (6:00 a 22:00)
            double porcentajeOcupacion = (horasReservadas / 16.0) * 100.0;

            Map<String, Object> filaReporte = new HashMap<>();
            filaReporte.put("ambienteId", amb.getId());
            filaReporte.put("nombre", amb.getNombre());
            filaReporte.put("horasReservadas", horasReservadas);
            filaReporte.put("porcentajeOcupacion", Math.min(porcentajeOcupacion, 100.0) + "%");

            reporte.add(filaReporte);
        }

        return reporte;
    }
}