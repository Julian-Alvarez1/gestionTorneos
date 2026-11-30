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

    private boolean perteneceAInscripcion(Inscripcion inscripcion, Usuario usuario) {
        
        if (inscripcion == null) {
            return false;
        }

        if (inscripcion.getUsuario() != null && inscripcion.getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
            return true;
        }

        if (inscripcion.getEquipo() != null) {
            
            List<EquipoMiembro> membresias = equipoMiembroRepo.findByUsuario(usuario);
            
            for (EquipoMiembro m : membresias) {
                if (m.getEquipo().getIdEquipo().equals(inscripcion.getEquipo().getIdEquipo())) {
                    return true;
                }
            }

        }
        
        return false;

    }

    private void validarEsAdministradorCreador(Torneo torneo, Usuario adminActual) {
        
        if (adminActual == null || !torneo.getAdministrador().getIdUsuario().equals(adminActual.getIdUsuario())) {
            throw new IllegalArgumentException("Solo el administrador creador del torneo puede gestionar sus partidas.");
        }

    }

    //Empareja una lista de jugadores para una ronda de eliminacion
    private List<Partida> generarRondaEliminacion(Torneo torneo, List<Inscripcion> competidores, int numeroRonda, LocalDateTime fechaBase) {
        
        List<Partida> partidas = new ArrayList<>();
        int indice = 0;
        int contadorPartida = 0;

        while (indice + 1 < competidores.size()) {

            Inscripcion local = competidores.get(indice);
            Inscripcion visitante = competidores.get(indice + 1);

            Partida partida = new Partida();
            partida.setTorneo(torneo);
            partida.setCompetidorLocal(local);
            partida.setCompetidorVisitante(visitante);
            partida.setNumeroRonda(numeroRonda);
            partida.setFechaHoraProgramada(fechaBase.plusMinutes(contadorPartida * 45L));
            partida.setEstadoPartida("PROGRAMADA");

            partidas.add(partida);
            indice += 2;
            contadorPartida++;

        }

        return partidas;

    }

    //Genera cruces de todos contra todos, organizados por jornadas
    private List<Partida> generarCrucesLiga(Torneo torneo, List<Inscripcion> competidores, LocalDateTime fechaBase) {
        
        List<Inscripcion> lista = new ArrayList<>(competidores);
        
        if (lista.size() % 2 != 0) {
            lista.add(null);
        }

        int n = lista.size();
        int totalRondas = n - 1;
        int mitad = n / 2;
        List<Partida> partidas = new ArrayList<>();
        int contadorGlobal = 0;

        for (int ronda = 0; ronda < totalRondas; ronda++) {

            for (int i = 0; i < mitad; i++) {

                Inscripcion local = lista.get(i);
                Inscripcion visitante = lista.get(n - 1 - i);

                if (local != null && visitante != null) {

                    Partida partida = new Partida();
                    partida.setTorneo(torneo);
                    partida.setCompetidorLocal(local);
                    partida.setCompetidorVisitante(visitante);
                    partida.setNumeroRonda(ronda + 1);
                    partida.setFechaHoraProgramada(fechaBase.plusHours(contadorGlobal));
                    partida.setEstadoPartida("PROGRAMADA");
                    partidas.add(partida);
                    contadorGlobal++;

                }

            }

            Inscripcion ultimo = lista.remove(n - 1);
            lista.add(1, ultimo);

        }

        return partidas;

    }

    public boolean esParticipanteDePartida(Partida partida, Usuario usuario) {
        
        if (usuario == null) {
            return false;
        }

        return perteneceAInscripcion(partida.getCompetidorLocal(), usuario) || perteneceAInscripcion(partida.getCompetidorVisitante(), usuario);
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

    //Asigna un arbitro y actualiza la fecha y hora programada de una partida
    @Transactional 
    public Partida asignarArbitroYFecha(Long idPartida, Long idArbitro, LocalDateTime nuevaFecha, Usuario adminActual){

        Partida partida = obtenerPartidaPorId(idPartida);
        validarEsAdministradorCreador(partida.getTorneo(), adminActual);

        if (idArbitro != null) {

            Usuario arbitro = usuarioRepo.findById(idArbitro).orElseThrow(() -> new IllegalArgumentException("El arbitro seleccionado no existe"));
            String rolArbitro = (arbitro.getRol() != null) ? arbitro.getRol().getNombreRol() : "";
            
            if (!"ARBITRO".equalsIgnoreCase(rolArbitro) && !"ÁRBITRO".equalsIgnoreCase(rolArbitro)) {
                throw new IllegalArgumentException("El usuario seleccionado no tiene el rol ARBITRO");
            }

            partida.setArbitro(arbitro);

        } else {
            partida.setArbitro(null);
        }

        if (nuevaFecha != null) {
            partida.setFechaHoraProgramada(nuevaFecha);
        }

        return partidaRepo.save(partida);

    }

    //Prmite a un jugador reportar el marcador y URL de evidencia de su partida
    @Transactional 
    public Partida reportarResultado(Long idPartida, Integer puntajeLocal, Integer puntajeVisitante, String evidenciaURL, Usuario jugador){

        Partida partida = obtenerPartidaPorId(idPartida);

        if ("FINALIZADA".equals(partida.getEstadoPartida())) {
            throw new IllegalArgumentException("Esta partida ya fue validada oficialmente y no permmite cambios");
        }

        if (!esParticipanteDePartida(partida, jugador)) {
            throw new IllegalArgumentException("Solo los competidores de esta partida pueden reportar su resultado");
        }

        if (puntajeLocal == null || puntajeVisitante == null || puntajeLocal < 0 || puntajeVisitante < 0) {
            throw new IllegalArgumentException("Los puntajes deben ser valores mayores o iguales a 0");
        }

        partida.setPuntajeLocal(puntajeLocal);
        partida.setPuntajeVisitante(puntajeVisitante);

        if (evidenciaURL != null && !evidenciaURL.trim().isEmpty()) {
            partida.setEvidenciaUrl(evidenciaURL.trim());
        }

        partida.setEstadoPartida("REPORTADA");

        return partidaRepo.save(partida);

    }

    //Valida y vuelve oficial el marcador final de una partida, SOLO lo ejecuta el arbitro o el admin
    @Transactional 
    public Partida validarResultado(Long idPartida, Integer puntajeLocal, Integer puntajeVisitante, Long idGanadorForzado, Usuario validador){

        Partida partida = obtenerPartidaPorId(idPartida);
        Torneo torneo = partida.getTorneo();

        boolean esAdminCreador = validador != null && torneo.getAdministrador().getIdUsuario().equals(validador.getIdUsuario());
        boolean esArbitroAsignado = validador != null && partida.getArbitro() != null && partida.getArbitro().getIdUsuario().equals(validador.getIdUsuario());

        if (!esAdminCreador && !esArbitroAsignado) {
            throw new IllegalArgumentException("Solo el arbitro o el administrador del torneo pueden validar resultaods");
        }

        if (puntajeLocal == null || puntajeVisitante == null || puntajeLocal < 0 || puntajeVisitante < 0) {
            throw new IllegalArgumentException("Los puntajes oficiales deben ser mayores o iguales a 0");
        }

        Inscripcion ganador = null;

        if (idGanadorForzado != null) {
            
            if (partida.getCompetidorLocal().getIdInscripcion().equals(idGanadorForzado)) {
                ganador = partida.getCompetidorLocal();
            } else if (partida.getCompetidorVisitante().getIdInscripcion().equals(idGanadorForzado)){
                ganador = partida.getCompetidorVisitante();
            } else {
                throw new IllegalArgumentException("El ganador no corresponde a los competidores de la partida");
            }
            
        } else if (puntajeLocal > puntajeVisitante) {
            ganador = partida.getCompetidorLocal();
        } else if (puntajeVisitante > puntajeLocal) {
            ganador = partida.getCompetidorVisitante();
        } else {
            
            if (!"LIGA".equalsIgnoreCase(torneo.getFormato())) {
                throw new  IllegalArgumentException("En formato de eliminacion debe existir un SOLO ganador");
            }

        }

        partida.setPuntajeLocal(puntajeLocal);
        partida.setPuntajeVisitante(puntajeVisitante);
        partida.setGanador(ganador);
        partida.setEstadoPartida("FINALIZADA");

        return partidaRepo.save(partida);

    }

}
