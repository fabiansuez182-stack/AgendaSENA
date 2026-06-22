package com.sena.agendasena.controller;

import com.sena.agendasena.model.Ambiente;
import com.sena.agendasena.model.Reserva;
import com.sena.agendasena.service.AgendaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AgendaController {

    private final AgendaService agendaService;

    public AgendaController(AgendaService agendaService) {
        this.agendaService = agendaService;
    }

    // 1. Registrar un ambiente -> POST /api/ambientes
    @PostMapping("/ambientes")
    public ResponseEntity<Ambiente> registrarAmbiente(@Valid @RequestBody Ambiente ambiente) {
        Ambiente nuevoAmbiente = agendaService.registrarAmbiente(ambiente);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoAmbiente);
    }

    // 2. Listar ambientes -> GET /api/ambientes
    @GetMapping("/ambientes")
    public ResponseEntity<List<Ambiente>> listarAmbientes() {
        return ResponseEntity.ok(agendaService.listarAmbientes());
    }

    // 3. Crear una reserva aplicando TODAS las reglas -> POST /api/reservas
    @PostMapping("/reservas")
    public ResponseEntity<Reserva> crearReserva(@Valid @RequestBody Reserva reserva) {
        Reserva nuevaReserva = agendaService.crearReserva(reserva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
    }

    // 4. Cancelar una reserva -> PATCH /api/reservas/{id}/cancelar
    @PatchMapping("/reservas/{id}/cancelar")
    public ResponseEntity<Reserva> cancelarReserva(@PathVariable Long id) {
        Reserva reservaCancelada = agendaService.cancelarReserva(id);
        return ResponseEntity.ok(reservaCancelada);
    }

    // 5. Ver las reservas activas de un ambiente en una fecha -> GET /api/ambientes/{id}/reservas
    @GetMapping("/ambientes/{id}/reservas")
    public ResponseEntity<List<Reserva>> verReservasPorAmbienteYFecha(
            @PathVariable Long id,
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(agendaService.listarReservasActivasPorAmbienteYFecha(id, fecha));
    }

    // 6. Listar los ambientes libres en un rango de tiempo dado -> GET /api/ambientes/disponibles
    @GetMapping("/ambientes/disponibles")
    public ResponseEntity<List<Ambiente>> verAmbientesDisponibles(
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam("fin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(agendaService.listarAmbientesDisponibles(inicio, fin));
    }

    // 7. Reporte de ocupación por fecha -> GET /api/reportes/ocupacion
    @GetMapping("/reportes/ocupacion")
    public ResponseEntity<List<Map<String, Object>>> obtenerReporteOcupacion(
            @RequestParam("fecha") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(agendaService.generarReporteOcupacion(fecha));
    }
}