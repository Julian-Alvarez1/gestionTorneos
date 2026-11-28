package com.example.gestionTorneos.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    //El jugador crea un equipo y se registra automaticamente como capitan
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

        equipo.setNombreEquipo(nombreLimpio);
        equipo.setEtiqueta(etiquetaLimpia);
        equipo.setCapitan(capitan);
        equipo.setFechaCreacion(LocalDate.now());

        Equipo equipoGuardado = equipoRepo.save(equipo);

        EquipoMiembro registroCapitan = new EquipoMiembro();
        registroCapitan.setEquipo(equipoGuardado);
        registroCapitan.setUsuario(capitan);
        registroCapitan.setEsCapitan(true);
        registroCapitan.setFechaUnion(LocalDate.now());

        equipoMiembroRepo.save(registroCapitan);

        return equipoGuardado;

    }

    private void validarEsCapitan(Equipo equipo, Usuario usuario) {
        if (!equipo.getCapitan().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new IllegalArgumentException("Solo el capitan del equipo puede realizar esta accion.");
        }
    }

    //Permite cambiar el nombre y la etiqueta de un equipo, solo SI es un capitan
    @Transactional 
    public Equipo editarEquipo(Long idEquipo, String nuevoNombre, String nuevaEtiqueta, Usuario usuarioActual){

        Equipo equipo = obtenerEquipoPorId(idEquipo);
        validarEsCapitan(equipo, usuarioActual);

        String nombreLimpio = nuevoNombre.trim();
        String etiquetaLimpia = nuevaEtiqueta.trim().toUpperCase();

        if (!equipo.getEtiqueta().equalsIgnoreCase(etiquetaLimpia) && equipoRepo.existsByEtiqueta(etiquetaLimpia)) {
            throw new IllegalArgumentException("La etiqueta ya esta en uso por otro equipo");
        }

        equipo.setNombreEquipo(nombreLimpio);
        equipo.setEtiqueta(etiquetaLimpia);

        return equipoRepo.save(equipo);

    }

    @Transactional 
    public void agregarMiembro(Long idEquipo, String nombreUsuarioJugador, Usuario usuarioActual){
        //CONTINUAR...
    }

}
