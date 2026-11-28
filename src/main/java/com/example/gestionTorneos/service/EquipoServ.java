package com.example.gestionTorneos.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.EquipoMiembro;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.repository.EquipoMiembroRepository;
import com.example.gestionTorneos.repository.EquipoRepository;
import com.example.gestionTorneos.repository.UsuarioRepository;

@Service 
public class EquipoServ {
    
    private final EquipoRepository equipoRepo;
    private final EquipoMiembroRepository equipoMiembroRepo;
    private final UsuarioRepository usuarioRepo;
    
    public EquipoServ(EquipoRepository equipoRepo, EquipoMiembroRepository equipoMiembroRepo, UsuarioRepository usuarioRepo){
        this.equipoRepo = equipoRepo;
        this.equipoMiembroRepo = equipoMiembroRepo;
        this.usuarioRepo = usuarioRepo;
    }

    //lista los equipos a los que pertenece un usuario (como un capitan o como un miembro)
    public List<EquipoMiembro> listarEquiposPorUsuarios(Usuario usuario){
        return equipoMiembroRepo.findByUsuario(usuario);
    }

    //busca el quipo por su Id (identificador), si no existe lanza una excepcion
    public Equipo obtenerEquipoPorId(Long idEquipo){
        return equipoRepo.findById(idEquipo).orElseThrow(() -> new IllegalArgumentException("El equipo solicitado no existe"));
    }

    //lista los integrantes que estan en un equipo
    public List<EquipoMiembro> listarMiembrosEquipo(Equipo equipo){
        return equipoMiembroRepo.findByEquipo(equipo);
    }

    @Transactional 
    public Equipo crearEquipo(Equipo equipo, Usuario capitan){
        String nombreLimpio = equipo.getNombreEquipo().trim();
        String etiquetaLimpia = equipo.getEtiqueta().trim().toUpperCase();

        if (equipoRepo.existsByNombreEquipo(nombreLimpio)) {
            throw new IllegalArgumentException("Ya existe un equipo con ese nombre");
        }

        if (equipoRepo.existsByEtiqueta(etiquetaLimpia)) {
            throw new IllegalArgumentException("La etiqueta (tag) ya esta en uso por otro equipo");
        }

        //Continuar...

    }

}
