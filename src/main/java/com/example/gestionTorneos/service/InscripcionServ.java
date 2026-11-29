package com.example.gestionTorneos.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.EquipoMiembro;
import com.example.gestionTorneos.entity.Inscripcion;
import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.repository.EquipoMiembroRepository;
import com.example.gestionTorneos.repository.InscripcionRepository;

@Service 
public class InscripcionServ {

    private final InscripcionRepository inscripcionRepo;
    private final TorneoServ torneoServ;
    private final EquipoServ equipoServ;
    private final EquipoMiembroRepository equipoMiembroRepo;

    public InscripcionServ(InscripcionRepository inscripcionRepo, TorneoServ torneoServ, EquipoServ equipoServ, EquipoMiembroRepository equipoMiembroRepo){

        this.inscripcionRepo = inscripcionRepo;
        this.torneoServ = torneoServ;
        this.equipoServ = equipoServ;
        this.equipoMiembroRepo = equipoMiembroRepo;

    }

    //Lista las inscripciones (aprobadas, pendientes y rechazadas) de algun torneo
    public List<Inscripcion> listarInscripcionesPorTorneos(Torneo torneo){

        return inscripcionRepo.findByTorneo(torneo);

    }

    //Lista unicamente las inscripciones aprobadas de algun torneo
    public List<Inscripcion> listarInscripcionesAprobadas(Torneo torneo){

        return inscripcionRepo.findByTorneoAndEstadoAprobacion(torneo, "APROBADA");

    }

    //Devuelve la cantidad de participantes que fueron aprobados en un torneo
    public Long contarInscripcionesAprobadas(Torneo torneo){

        return inscripcionRepo.countByTorneoAndEstadoAprobacion(torneo, "APROBADA");

    }

    //Lista las inscirpciones de un jugador de manera individual
    public List<Inscripcion> listarMisInscripcionesIndividuales(Usuario jugador){

        List<Inscripcion> todas = inscripcionRepo.findByUsuario(jugador);
        List<Inscripcion> individuales = new ArrayList<>();

        for (Inscripcion ins : todas) {
            if (ins.getEquipo() == null) {
                individuales.add(ins);
            }
        }
        return individuales;

    }
    
    //Lista las inscripciones en torneos por equipos donde participe el jugador
    public List<Inscripcion> listarInscripcionesDeMisEquipos(Usuario jugador){

        List<EquipoMiembro> membresias = equipoMiembroRepo.findByUsuario(jugador);
        List<Inscripcion> resultado = new ArrayList<>();

        for(EquipoMiembro membresia : membresias){
            resultado.addAll(inscripcionRepo.findByEquipo(membresia.getEquipo()));
        }

        return resultado;

    }

    //Registra la solicitud de un jugador individual para un torneo ABIERTO
    @Transactional 
    public Inscripcion inscribirIndividual(Long idTorneo, Usuario jugador){

        if (jugador == null || !"JUGADOR".equals(jugador.getRol().getNombreRol())) {
            throw new IllegalArgumentException("Solo un usuario JUGADOR puede inscribirse");
        }

        Torneo torneo = torneoServ.obteneTorneoPorId(idTorneo);

        if (!"ABIERTO".equals(torneo.getEstado())) {
            throw new IllegalArgumentException("Este torneo no tiene inscripciones abiertas actualmente");
        }

        if (!"INDIVIDUAL".equals(torneo.getModalidad())) {
            throw new IllegalArgumentException("Este torneo es por Equipos, debes inscribir una escuadra");
        }

        if (inscripcionRepo.existsByTorneoAndUsuario(torneo, jugador)) {
            throw new IllegalArgumentException("Ya tienes una solicitud registrada en este torneo");
        }

        if (contarInscripcionesAprobadas(torneo) >= torneo.getCupoMaximo()) {
            throw new IllegalArgumentException("El torneo ya alcanzo el maximo de cupos");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setTorneo(torneo);
        inscripcion.setUsuario(jugador);
        inscripcion.setEquipo(null);
        inscripcion.setFechaRegistro(LocalDateTime.now());
        inscripcion.setEstadoAprobacion("PENDIENTE");

        return inscripcionRepo.save(inscripcion);

    }

    //Registra la solicitud de inscripcion de un equipo, la cual realiza solamente el capitan
    @Transactional 
    public Inscripcion inscribirEquipo(Long idTorneo, Long idEquipo, Usuario capitan){

        if (capitan == null || !"JUGADOR".equals(capitan.getRol().getNombreRol())) {
            throw new  IllegalArgumentException("Solo un jugador capitan puede inscribir un equipo");
        }

        Torneo torneo = torneoServ.obteneTorneoPorId(idTorneo);

        if (!"ABIERTO".equals(torneo.getEstado())) {
            throw new IllegalArgumentException("Este torneo no tiene inscripciones abiertas");
        }

        if (!"EQUIPOS".equals(torneo.getModalidad())) {
            throw new IllegalArgumentException("Este torneo es de modalidad (1v1)");
        }

        Equipo equipo = equipoServ.obtenerEquipoPorId(idEquipo);

        if (!equipo.getCapitan().getIdUsuario().equals(capitan.getIdUsuario())) {
            throw new IllegalArgumentException("Solo el capitan del equipo puede inscribirlo en un torneo");
        }

        if (inscripcionRepo.existsByTorneoAndEquipo(torneo, equipo)) {
            throw new IllegalArgumentException("Este equipo ya tiene una solicitud registrada en el torneo");
        }

        if (contarInscripcionesAprobadas(torneo) >= torneo.getCupoMaximo()) {
            throw new IllegalArgumentException("El torneo ya alcanzo el maximo de cupos");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setTorneo(torneo);
        inscripcion.setUsuario(capitan);
        inscripcion.setEquipo(equipo);
        inscripcion.setFechaRegistro(LocalDateTime.now());
        inscripcion.setEstadoAprobacion("PENDIENTE");
        
        return inscripcionRepo.save(inscripcion);

    }

    //Aprueba o rechaza alguna solicitud de inscripcion, SOLO el administrador creador del torneo puede realizar esta accion
    @Transactional 
    public Inscripcion cambiarEstadoAprobacion(Long idInscripcion, String nuevoEstado, Usuario adminActual){

        Inscripcion inscripcion = inscripcionRepo.findById(idInscripcion).orElseThrow(() -> new IllegalArgumentException("La inscripcion solicitada no existe"));

        Torneo torneo = inscripcion.getTorneo();

        if (adminActual == null || !torneo.getAdministrador().getIdUsuario().equals(adminActual.getIdUsuario())) {
            throw new IllegalArgumentException("Solo el administrador creador del torneo puede gestionar las inscripciones");
        }

        if (nuevoEstado == null) {
            throw new IllegalArgumentException("Debes indicar un estado de aprobacion valido");
        }
        
        String estadoNormalizado = nuevoEstado.trim().toUpperCase();

        if (!"APROBADA".equals(estadoNormalizado) && !"RECHAZADA".equals(estadoNormalizado)) {
            throw new IllegalArgumentException("Estado no permitido. Usa APROBADA o RECHAZADA");
        }

        if ("APROBADA".equals(estadoNormalizado) && !"APROBADA".equals(inscripcion.getEstadoAprobacion())) {
            long aprobados = contarInscripcionesAprobadas(torneo);
            if (aprobados >= torneo.getCupoMaximo()) {
                throw new IllegalArgumentException("No se puede aprobar: el torneo alcanzo el maximo de cupos (" + torneo.getCupoMaximo() + ").");
            }
        }

        inscripcion.setEstadoAprobacion(estadoNormalizado);
        return inscripcionRepo.save(inscripcion);

    }
    
}
