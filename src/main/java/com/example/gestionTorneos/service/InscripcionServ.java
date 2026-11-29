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

    //CONTINUAR....
    
}
