package com.sena.agendasena.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "ambientes")
public class Ambiente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Enumerated(EnumType.STRING)
    private TipoAmbiente tipo;

    private Integer capacidad;

    private Boolean activo = true;
}