package com.example.gestionTorneos.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.repository.TorneoRepository;

@Service 
public class TorneoServ {
    
    private static final Set<String> ESTADOS_VALIDOS = Set.of("ABIERTO", "EN_CURSO", "FINALIZADO", "CANCELADO");

    private final TorneoRepository torneoRepo;

    public TorneoServ(TorneoRepository torneoRepo){
        this.torneoRepo = torneoRepo;
    }

    //Lista los torneos registrados por fecha de inicio
    public List<Torneo> listarTodosTorneos(){
        return torneoRepo.findAllByOrderByFechaInicio();
    }

    //Lista los torneos que fueron creados por un administrador en especifico
    public List<Torneo> listarTorneosPorAdmin(Usuario administrador){
        return torneoRepo.findByAdministrador(administrador);
    }

    //Lista todos los torneos ABIERTOS
    public List<Torneo> listarTorneosAbiertos(){
        return torneoRepo.findByEstado("ABIERTO");
    }

    //Busca el torneo por su ID
    public Torneo obteneTorneoPorId(Long idTorneo) {
        return torneoRepo.findById(idTorneo).orElseThrow(() -> new IllegalArgumentException("El torneo solicitado no existe"));
    }

    //Valida los campos obligatorios, cupos minimos y fechas que sean consistentes
    private void validarDatosTorneo(Torneo torneo) {
        if (torneo.getTitulo() == null || torneo.getTitulo().trim().isEmpty()) {
            throw new IllegalArgumentException("El título del torneo es obligatorio.");
        }
        if (torneo.getVideojuego() == null || torneo.getVideojuego().trim().isEmpty()) {
            throw new IllegalArgumentException("El videojuego es obligatorio.");
        }
        if (torneo.getModalidad() == null || torneo.getModalidad().trim().isEmpty()) {
            throw new IllegalArgumentException("La modalidad del torneo es obligatoria.");
        }
        if (torneo.getFormato() == null || torneo.getFormato().trim().isEmpty()) {
            throw new IllegalArgumentException("El formato del torneo es obligatorio.");
        }
        if (torneo.getCupoMaximo() == null || torneo.getCupoMaximo() < 2) {
            throw new IllegalArgumentException("El cupo máximo debe ser de al menos 2 participantes.");
        }
        if (torneo.getFechaInicio() == null || torneo.getFechaFin() == null) {
            throw new IllegalArgumentException("Las fechas de inicio y finalización son obligatorias.");
        }
        if (torneo.getFechaFin().isBefore(torneo.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha de finalización no puede ser anterior a la fecha de inicio.");
        }
    }

    //Crea un torneo validando cupos minimos, fechas y el rol ADMINISTRADOR
    @Transactional 
    public Torneo crearTorneo(Torneo torneo, Usuario administrador) {

        if (administrador == null || !"ADMINISTRADOR".equals(administrador.getRol().getNombreRol())) {
            throw new IllegalArgumentException("Solo un usuario ADMINISTRADOR puede crear torneos");
        }

        validarDatosTorneo(torneo);

        torneo.setTitulo(torneo.getTitulo().trim());
        torneo.setVideojuego(torneo.getVideojuego().trim());
        torneo.setModalidad(torneo.getModalidad().trim().toUpperCase());
        torneo.setFormato(torneo.getFormato().trim().toUpperCase());
        torneo.setAdministrador(administrador);
        torneo.setEstado("ABIERTO");

        return torneoRepo.save(torneo);

    }

    //Verifica que el usuario seal el administrador creador del torneo
    private void validarEsAdministradorCreador(Torneo torneo, Usuario adminActual) {
        if (adminActual == null
                || !torneo.getAdministrador().getIdUsuario().equals(adminActual.getIdUsuario())) {
            throw new IllegalArgumentException("Solo el administrador creador del torneo puede modificarlo.");
        }
    }

    //Edita los datos de un torneo existente, SOLO si es el administrador creador
    @Transactional 
    public Torneo editarTorneo(Long idTorneo, Torneo datosActuaizados, Usuario adminActual){

        Torneo torneo = obteneTorneoPorId(idTorneo);
        validarEsAdministradorCreador(torneo, adminActual);
        validarDatosTorneo(datosActuaizados);

        torneo.setTitulo(datosActuaizados.getTitulo().trim());
        torneo.setVideojuego(datosActuaizados.getVideojuego().trim());
        torneo.setModalidad(datosActuaizados.getModalidad().trim());
        torneo.setFormato(datosActuaizados.getFormato().trim());
        torneo.setCupoMaximo(datosActuaizados.getCupoMaximo());
        torneo.setFechaInicio(datosActuaizados.getFechaInicio());
        torneo.setFechaFin(datosActuaizados.getFechaFin());

        return torneoRepo.save(torneo);

    }

    //Cambia el estado del torneo (ABIERTO, EN_CURSO, FINALIZADO, CANCELADO)
    @Transactional 
    public Torneo cambiarEstadoTorneo(Long idTorneo, String nuevoEstado, Usuario adminActual){

        Torneo torneo = obteneTorneoPorId(idTorneo);
        validarEsAdministradorCreador(torneo, adminActual);

        if (nuevoEstado == null || !ESTADOS_VALIDOS.contains(nuevoEstado.trim().toUpperCase())) {
            throw new  IllegalArgumentException("El estado seleccionado no es valido");
        }

        torneo.setEstado(nuevoEstado.trim().toUpperCase());
        return torneoRepo.save(torneo);

    }

}
