package com.example.gestionTorneos.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "partidas")
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_partida")
    private Long idPartida;

    @ManyToOne
    @JoinColumn(name = "id_torneo", nullable = false)
    private Torneo torneo;

    @ManyToOne
    @JoinColumn(name = "id_competidor_local", nullable = false)
    private Inscripcion competidorLocal;

    @ManyToOne
    @JoinColumn(name = "id_competidor_visitante", nullable = false)
    private Inscripcion competidorVisitante;

    @ManyToOne
    @JoinColumn(name = "id_ganador", nullable = true)
    private Inscripcion ganador;

    @ManyToOne
    @JoinColumn(name = "id_arbitro", nullable = true)
    private Usuario arbitro;

    @Column(name = "numero_ronda", nullable = false)
    private Integer numeroRonda;

    @Column(name = "fecha_hora_programada", nullable = false)
    private LocalDateTime fechaHoraProgramada;

    @Column(name = "puntaje_local", nullable = true)
    private Integer puntajeLocal;

    @Column(name = "puntaje_visitante", nullable = true)
    private Integer puntajeVisitante;

    @Column(name = "evidencia_url", nullable = true, length = 255)
    private String evidenciaUrl;

    @Column(name = "estado_partida", nullable = false, length = 20)
    private String estadoPartida;

    // Constructor vacío obligatorio para JPA
    public Partida() {
    }

    // Constructor con parámetros
    public Partida(Torneo torneo, Inscripcion competidorLocal, Inscripcion competidorVisitante, Inscripcion ganador, Usuario arbitro, Integer numeroRonda, LocalDateTime fechaHoraProgramada, Integer puntajeLocal, Integer puntajeVisitante, String evidenciaUrl, String estadoPartida) {
        this.torneo = torneo;
        this.competidorLocal = competidorLocal;
        this.competidorVisitante = competidorVisitante;
        this.ganador = ganador;
        this.arbitro = arbitro;
        this.numeroRonda = numeroRonda;
        this.fechaHoraProgramada = fechaHoraProgramada;
        this.puntajeLocal = puntajeLocal;
        this.puntajeVisitante = puntajeVisitante;
        this.evidenciaUrl = evidenciaUrl;
        this.estadoPartida = estadoPartida;
    }

    // Getters y Setters
    public Long getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(Long idPartida) {
        this.idPartida = idPartida;
    }

    public Torneo getTorneo() {
        return torneo;
    }

    public void setTorneo(Torneo torneo) {
        this.torneo = torneo;
    }

    public Inscripcion getCompetidorLocal() {
        return competidorLocal;
    }

    public void setCompetidorLocal(Inscripcion competidorLocal) {
        this.competidorLocal = competidorLocal;
    }

    public Inscripcion getCompetidorVisitante() {
        return competidorVisitante;
    }

    public void setCompetidorVisitante(Inscripcion competidorVisitante) {
        this.competidorVisitante = competidorVisitante;
    }

    public Inscripcion getGanador() {
        return ganador;
    }

    public void setGanador(Inscripcion ganador) {
        this.ganador = ganador;
    }

    public Usuario getArbitro() {
        return arbitro;
    }

    public void setArbitro(Usuario arbitro) {
        this.arbitro = arbitro;
    }

    public Integer getNumeroRonda() {
        return numeroRonda;
    }

    public void setNumeroRonda(Integer numeroRonda) {
        this.numeroRonda = numeroRonda;
    }

    public LocalDateTime getFechaHoraProgramada() {
        return fechaHoraProgramada;
    }

    public void setFechaHoraProgramada(LocalDateTime fechaHoraProgramada) {
        this.fechaHoraProgramada = fechaHoraProgramada;
    }

    public Integer getPuntajeLocal() {
        return puntajeLocal;
    }

    public void setPuntajeLocal(Integer puntajeLocal) {
        this.puntajeLocal = puntajeLocal;
    }

    public Integer getPuntajeVisitante() {
        return puntajeVisitante;
    }

    public void setPuntajeVisitante(Integer puntajeVisitante) {
        this.puntajeVisitante = puntajeVisitante;
    }

    public String getEvidenciaUrl() {
        return evidenciaUrl;
    }

    public void setEvidenciaUrl(String evidenciaUrl) {
        this.evidenciaUrl = evidenciaUrl;
    }

    public String getEstadoPartida() {
        return estadoPartida;
    }

    public void setEstadoPartida(String estadoPartida) {
        this.estadoPartida = estadoPartida;
    }
}