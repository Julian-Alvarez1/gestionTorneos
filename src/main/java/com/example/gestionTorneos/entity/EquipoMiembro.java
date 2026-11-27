package com.example.gestionTorneos.entity;

import java.time.LocalDate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "equipo_miembros",
    uniqueConstraints = @UniqueConstraint(columnNames = {"id_equipo", "id_usuario"})
)
public class EquipoMiembro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_miembro")
    private Long idMiembro;

    @ManyToOne
    @JoinColumn(name = "id_equipo", nullable = false)
    private Equipo equipo;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "es_capitan", nullable = false)
    private Boolean esCapitan;

    @Column(name = "fecha_union", nullable = false)
    private LocalDate fechaUnion;

    // Constructor vacío obligatorio para JPA
    public EquipoMiembro() {
    }

    // Constructor con parámetros
    public EquipoMiembro(Equipo equipo, Usuario usuario, Boolean esCapitan, LocalDate fechaUnion) {
        this.equipo = equipo;
        this.usuario = usuario;
        this.esCapitan = esCapitan;
        this.fechaUnion = fechaUnion;
    }

    // Getters y Setters
    public Long getIdMiembro() {
        return idMiembro;
    }

    public void setIdMiembro(Long idMiembro) {
        this.idMiembro = idMiembro;
    }

    public Equipo getEquipo() {
        return equipo;
    }

    public void setEquipo(Equipo equipo) {
        this.equipo = equipo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Boolean getEsCapitan() {
        return esCapitan;
    }

    public void setEsCapitan(Boolean esCapitan) {
        this.esCapitan = esCapitan;
    }

    public LocalDate getFechaUnion() {
        return fechaUnion;
    }

    public void setFechaUnion(LocalDate fechaUnion) {
        this.fechaUnion = fechaUnion;
    }
}