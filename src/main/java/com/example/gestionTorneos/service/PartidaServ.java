package com.example.gestionTorneos.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionTorneos.entity.EquipoMiembro;
import com.example.gestionTorneos.entity.Inscripcion;
import com.example.gestionTorneos.entity.Partida;
import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.repository.EquipoMiembroRepository;
import com.example.gestionTorneos.repository.InscripcionRepository;
import com.example.gestionTorneos.repository.PartidaRepository;
import com.example.gestionTorneos.repository.TorneoRepository;
import com.example.gestionTorneos.repository.UsuarioRepository;

@Service 
public class PartidaServ {
    
    private final PartidaRepository partidaRepo;
    private final TorneoRepository torneoRepo;
    private final InscripcionRepository inscripcionRepo;
    private final EquipoMiembroRepository equipoMiembroRepo;
    private final UsuarioRepository usuarioRepo;

    public PartidaServ(PartidaRepository partidaRepo, TorneoRepository torneoRepo, InscripcionRepository inscripcionRepo, EquipoMiembroRepository equipoMiembroRepo, UsuarioRepository usuarioRepo){

        this.partidaRepo = partidaRepo;
        this.torneoRepo = torneoRepo;
        this.inscripcionRepo = inscripcionRepo;
        this.equipoMiembroRepo = equipoMiembroRepo;
        this.usuarioRepo = usuarioRepo;

    }

    //Busca una partida por su ID
    public Partida obtenerPartidaPorId(Long idPartida){
        
        return partidaRepo.findById(idPartida).orElseThrow(() -> new IllegalArgumentException("La partida solicitada no existe"));
    
    }

    //Lista todas las partidas de un torneo ordenadas por numero de ronda
    public List<Partida> listaPartidasPorTorneo(Torneo torneo) {

        return partidaRepo.findByTorneoOrderByNumeroRondaAsc(torneo);
    }

    //Lista las partidas asignadas a un arbitro en especifico
    public List<Partida> listaPartidasPorArbitro(Usuario arbitro){

        return partidaRepo.findByArbitro(arbitro);

    }

    //Lista todas las partidas en las que participa un jugador de manera individual o por equipos
    public List<Partida> listarMisPartidas(Usuario jugador){

        List<Inscripcion> misInscripciones = new ArrayList<>();
        misInscripciones.addAll(inscripcionRepo.findByUsuario(jugador));

        List<EquipoMiembro> membresias = equipoMiembroRepo.findByUsuario(jugador);

        for (EquipoMiembro membresia : membresias) {
            misInscripciones.addAll(inscripcionRepo.findByEquipo(membresia.getEquipo()));
        }

        Map<Long, Partida> partidasUnicas = new LinkedHashMap<>();
        
        for (Inscripcion ins : misInscripciones){
            List<Partida> encontradas = partidaRepo.findByCompetidorLocalOrCompetidorVisitante(ins, ins);
            for (Partida p : encontradas) {
                partidasUnicas.put(p.getIdPartida(), p);
            }
        }

        return new ArrayList<>(partidasUnicas.values());

    }

    //Lista los usuarios con el rol ARBITRO
    public List<Usuario> listarArbitrosDisponibles() {

        List<Usuario> arbitros = new ArrayList<>();

        for (Usuario u : usuarioRepo.findAll()) {

            if (u.getRol() != null) {
                String nombreRol = u.getRol().getNombreRol();
                if ("ARBITRO".equalsIgnoreCase(nombreRol) || "ÁRBITRO".equalsIgnoreCase(nombreRol)) {
                    arbitros.add(u);
                }
            }

        }

        return arbitros;

    }

    //Genera los enfrentamientos iniciales a partir de los competidores aprobados, tambien cambia el estado del torneo a EN_CURSO
    @Transactional 
    public List<Partida> generarEnfrentamientos(Long idTorneo, Usuario adminActual) {

        Torneo torneo = torneoRepo.findById(idTorneo).orElseThrow(() -> new IllegalArgumentException("El torneo solicitado no existe"));

        validarEsAdministradorCreador(torneo, adminActual);

        if ("FINALIZADO".equals(torneo.getEstado()) || "CANCELADO".equals(torneo.getEstado())) {
            throw new IllegalArgumentException("No se pueden generar partidas en un torneo finalizado o cancelado");
        }

        if (!partidaRepo.findByTorneoOrderByNumeroRondaAsc(torneo).isEmpty()) {
            throw new IllegalArgumentException("Este torneo ya tiene enfrentamientos generados");
        }

        List<Inscripcion> aprobados = inscripcionRepo.findByTorneoAndEstadoAprobacion(torneo, "APROBADA");
        if (aprobados.size() < 2) {
            throw new IllegalArgumentException("Se necesitan por lo menos 2 competidores aprobados para generar partidas");
        }

        List<Inscripcion> participantes = new ArrayList<>(aprobados);
        Collections.shuffle(participantes);

        List<Partida> partidasGeneradas = new ArrayList<>();
        LocalDateTime fechaBase = LocalDateTime.now().plusHours(2);

        if ("LIGA".equalsIgnoreCase(torneo.getFormato())) {
            partidasGeneradas = generarCrucesLiga(torneo, participantes, fechaBase);
        } else {
            partidasGeneradas = generarRondaEliminacion(torneo, participantes, 1, fechaBase);
        }

        torneo.setEstado("EN_CURSO");
        torneoRepo.save(torneo);

        return partidaRepo.saveAll(partidasGeneradas);

    }

    //Genera la siguiente ronda en torneos por eliminacion cuando la ronda actual finalizo
    @Transactional 
    public List<Partida> generarSiguienteRonda(Long idTorneo, Usuario adminActual){

        Torneo torneo = torneoRepo.findById(idTorneo).orElseThrow(() -> new IllegalArgumentException("El torneo solicitado no existe"));

        validarEsAdministradorCreador(torneo, adminActual);

        if ("LIGA".equalsIgnoreCase(torneo.getFormato())) {
            throw new IllegalArgumentException("El formato LIGA genera todas sus jornadas desde el inicio");
        }

        List<Partida> todas = partidaRepo.findByTorneoOrderByNumeroRondaAsc(torneo);
        if (todas.isEmpty()) {
            throw new IllegalArgumentException("Aun no se ha generado la primera ronda del torneo");
        }

        int rondaActual = 1;
        for (Partida p : todas){

            if (p.getNumeroRonda() > rondaActual) {
                rondaActual = p.getNumeroRonda();
            }

        }

        List<Partida> partidasRondaActual= partidaRepo.findByTorneoAndNumeroRonda(torneo, rondaActual);
        List<Inscripcion> ganadores = new ArrayList<>();

        for (Partida p : partidasRondaActual){

            if (!"FINALIZADA".equals(p.getEstadoPartida())) {
                throw new IllegalArgumentException("Todas las partidas del a ronda " + rondaActual + " deben estar finalizad");
            }

            if (p.getGanador() != null) {
                ganadores.add(p.getGanador());
            }

        }

        if (ganadores.size() < 2) {
            torneo.setEstado("FINALIZADO");
            torneoRepo.save(torneo);
            throw new IllegalArgumentException("El torneo ya tiene un campeom definito y fue marcado como FINALIZADO");
        }

        LocalDateTime fechaSiguiente = LocalDateTime.now().plusHours(2);
        List<Partida> nuevasPartidas = generarRondaEliminacion(torneo, ganadores, rondaActual + 1, fechaSiguiente);

        return partidaRepo.saveAll(nuevasPartidas);

    }

}
