#  Sistema de Gestión de Agendamiento SENA (AgendaSENA)

Este proyecto consiste en una API REST desarrollada con **Spring Boot** para gestionar la reserva de ambientes de formación (salas, laboratorios y auditorios), garantizando el estricto cumplimiento de las reglas de negocio institucionales y previniendo conflictos de horarios.

---

##  Tecnologías Utilizadas

* **Backend:** Java 25 (JDK 25.0.2)
* **Framework:** Spring Boot 3.4.10
* **Persistencia:** Spring Data JPA / Hibernate
* **Base de Datos:** H2 Database (En memoria, ideal para pruebas de simulación)
* **Formatos de Intercambio:** JSON
* **Pruebas de API:** Archivo nativo `.http` integrado en IntelliJ IDEA

---

## Reglas de Negocio Implementadas

El sistema valida de manera automatizada las siguientes condiciones antes de registrar cualquier reserva:
1. **Regla 1 (Solapamiento):** No se permiten cruces de horarios en el mismo ambiente.
2. **Regla 2 (Capacidad):** El número de aprendices no puede superar el límite del ambiente.
3. **Regla 3 (Horario Institucional):** Reservas únicamente entre las 06:00 y las 22:00, con duración de 1 a 4 horas.
4. **Regla 4 (Estado del Ambiente):** No se pueden reservar ambientes marcados como inactivos.
5. **Regla 5 (Límite por Instructor):** Un instructor puede tener un máximo de 3 reservas activas por día.
6. **Regla 6 (Cancelaciones):** Al cancelar, el espacio se libera inmediatamente.
7. **Regla 7 (Validación Temporal):** No se permiten reservas con fechas en el pasado.

---

##  Instrucciones de Ejecución

### Pasos para levantar el servidor local:

1. **Clonar el repositorio:**
   ```bash
   git clone <https://github.com/fabiansuez182-stack/AgendaSENA.git>