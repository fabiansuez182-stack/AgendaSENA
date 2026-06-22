# Sistema de Gestión de Agendamiento SENA (AgendaSENA)

API REST desarrollada con **Spring Boot** para gestionar la reserva de ambientes de formación (salas, laboratorios y auditorios), garantizando el cumplimiento de las reglas de negocio institucionales.

---

## Tecnologías Utilizadas

* **Backend:** Java 21
* **Framework:** Spring Boot 3.4.10
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** H2 (en memoria)
* **Validación:** Bean Validation (Jakarta)
* **Pruebas de API:** Archivo `pruebas.http` (compatible con IntelliJ IDEA, VS Code REST Client)

---

## Reglas de Negocio Implementadas

1. **Sin cruces de horario:** No se permiten solapamientos parciales ni totales en el mismo ambiente.
2. **Capacidad:** El número de aprendices no puede superar la capacidad del ambiente.
3. **Horario institucional:** Reservas solo entre 06:00 y 22:00, con duración entre 1 y 4 horas.
4. **Ambientes inactivos:** No se puede reservar un ambiente desactivado.
5. **Límite por instructor:** Máximo 3 reservas activas por instructor en el mismo día.
6. **Cancelación anticipada:** Solo se puede cancelar con al menos 2 horas antes del inicio. La reserva NO se elimina, cambia a estado CANCELADA.
7. **Sin reservas en pasado:** La fecha de inicio debe ser posterior al momento actual.

---

## Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/ambientes` | Registrar un ambiente |
| GET | `/api/ambientes` | Listar ambientes activos |
| POST | `/api/reservas` | Crear una reserva (aplica TODAS las reglas) |
| PATCH | `/api/reservas/{id}/cancelar` | Cancelar una reserva |
| GET | `/api/ambientes/{id}/reservas?fecha=YYYY-MM-DD` | Reservas activas de un ambiente en una fecha |
| GET | `/api/ambientes/disponibles?inicio=...&fin=...` | Ambientes libres en un rango de tiempo |
| GET | `/api/reportes/ocupacion?fecha=YYYY-MM-DD` | Reporte de ocupación del día |

---

## Instrucciones de Ejecución

### Requisitos

- JDK 21+
- Maven (incluye wrapper `mvnw`)

### Pasos

```bash
# Clonar el repositorio
git clone https://github.com/fabiansuez182-stack/AgendaSENA.git
cd AgendaSENA

# Compilar y ejecutar
./mvnw spring-boot:run
```

La aplicación iniciará en `http://localhost:8080`.

### Consola H2

Acceder a `http://localhost:8080/h2-console` con:
- JDBC URL: `jdbc:h2:mem:agendasenadb`
- Usuario: `sa`
- Contraseña: *(vacío)*

### Ejecutar pruebas

Abrir `src/main/resources/pruebas.http` y ejecutar cada petición desde IntelliJ IDEA o VS Code (REST Client).

---

## Estructura del Proyecto

```
src/main/java/com/sena/agendasena/
├── AgendasenaApplication.java       # Clase principal
├── controller/
│   └── AgendaController.java        # Controlador REST
├── service/
│   └── AgendaService.java           # Lógica de negocio (7 reglas)
├── repository/
│   ├── AmbienteRepository.java      # CRUD ambientes
│   └── ReservaRepository.java       # Consultas personalizadas
├── model/
│   ├── Ambiente.java                # Entidad ambiente
│   ├── Reserva.java                 # Entidad reserva
│   ├── TipoAmbiente.java            # Enum SALA, LABORATORIO, AUDITORIO
│   └── EstadoReserva.java           # Enum ACTIVA, CANCELADA, FINALIZADA
└── exception/
    ├── BadRequestException.java     # Error 400
    ├── ConflictException.java       # Error 409
    └── GlobalExceptionHandler.java  # Manejador centralizado
```

---

## Criterios de Evaluación

| Criterio | Peso |
|----------|------|
| Modelo de datos y relación JPA | 15% |
| Reglas de negocio en servicio | 35% |
| Endpoints disponibilidad y reporte | 20% |
| Manejo de errores HTTP | 15% |
| Calidad del código y README | 15% |
