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

        //Continuar...

    }

}
