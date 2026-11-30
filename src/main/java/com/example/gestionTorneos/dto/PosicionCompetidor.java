package com.example.gestionTorneos.dto;

import com.example.gestionTorneos.entity.Inscripcion;

public class PosicionCompetidor {

    private int puesto;
    private Inscripcion inscripcion;
    private String nombreParticipante;
    private int partidasJugadas;
    private int victorias;
    private int empates;
    private int derrotas;
    private int puntosFavor;
    private int puntosContra;
    private int diferenciaPuntos;
    private int puntosTabla;
    private int rondaMaxima;

    public PosicionCompetidor(){

    }

    public PosicionCompetidor(Inscripcion inscripcion, String nombreParticipante){

        this.puesto = 0;
        this.inscripcion = inscripcion;
        this.nombreParticipante = nombreParticipante;
        this.partidasJugadas = 0;
        this.victorias = 0;
        this.empates = 0;
        this.derrotas = 0;
        this.puntosFavor = 0;
        this.puntosContra = 0;
        this.diferenciaPuntos = 0;
        this.puntosTabla = 0;
        this.rondaMaxima = 1;

    }

    public int getPuesto() {
        return puesto;
    }

    public void setPuesto(int puesto) {
        this.puesto = puesto;
    }

    public Inscripcion getInscripcion() {
        return inscripcion;
    }

    public void setInscripcion(Inscripcion inscripcion) {
        this.inscripcion = inscripcion;
    }

    public String getNombreParticipante() {
        return nombreParticipante;
    }

    public void setNombreParticipante(String nombreParticipante) {
        this.nombreParticipante = nombreParticipante;
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public void setPartidasJugadas(int partidasJugadas) {
        this.partidasJugadas = partidasJugadas;
    }

    public int getVictorias() {
        return victorias;
    }

    public void setVictorias(int victorias) {
        this.victorias = victorias;
    }

    public int getEmpates() {
        return empates;
    }

    public void setEmpates(int empates) {
        this.empates = empates;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public void setDerrotas(int derrotas) {
        this.derrotas = derrotas;
    }

    public int getPuntosFavor() {
        return puntosFavor;
    }

    public void setPuntosFavor(int puntosFavor) {
        this.puntosFavor = puntosFavor;
    }

    public int getPuntosContra() {
        return puntosContra;
    }

    public void setPuntosContra(int puntosContra) {
        this.puntosContra = puntosContra;
    }

    public int getDiferenciaPuntos() {
        return diferenciaPuntos;
    }

    public void setDiferenciaPuntos(int diferenciaPuntos) {
        this.diferenciaPuntos = diferenciaPuntos;
    }

    public int getPuntosTabla() {
        return puntosTabla;
    }

    public void setPuntosTabla(int puntosTabla) {
        this.puntosTabla = puntosTabla;
    }

    public int getRondaMaxima() {
        return rondaMaxima;
    }

    public void setRondaMaxima(int rondaMaxima) {
        this.rondaMaxima = rondaMaxima;
    }
    
}
