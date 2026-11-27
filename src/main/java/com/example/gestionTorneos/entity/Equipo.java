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

@Entity 
@Table(name = "equipos")
public class Equipo {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipo")
    private Long idEquipo;

    @ManyToOne 
    @JoinColumn(name = "id_capitan", nullable = false)
    private Usuario capitan;

    @Column(name = "nombre_equipo", nullable = false, unique = true, length = 80)
    private String nombreEquipo;

    @Column(name = "etiqueta", nullable = false, unique = true, length = 10)
    private String etiqueta;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDate fechaCreacion;

    public Equipo(){
    }

    public Equipo(Usuario capitan, String nombreEquipo, String etiqueta, LocalDate fechaCreacion){
        this.capitan = capitan;
        this.nombreEquipo = nombreEquipo;
        this.etiqueta = etiqueta;
        this.fechaCreacion = fechaCreacion;
    }

    public Long getIdEquipo(){
        return idEquipo;
    }

    public void setIdEquipo(Long idEquipo){
        this.idEquipo = idEquipo;
    }

    public Usuario getCapitan(){
        return capitan;
    }

    public void setCapitan(Usuario capitan){
        this.capitan = capitan;
    }

    public String getNombreEquipo(){
        return nombreEquipo;
    }

    public void setNombreEquipo(String nombreEquipo){
        this.nombreEquipo = nombreEquipo;
    }
    
    public String getEtiqueta(){
        return etiqueta;
    }

    public void setEtiqueta(String etiqueta){
        this.etiqueta = etiqueta;
    }

    public LocalDate getFechaCreacion(){
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion){
        this.fechaCreacion = fechaCreacion;
    }

}
