package com.example.gestionTorneos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.Inscripcion;
import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByTorneo(Torneo torneo);

    List<Inscripcion> findByTorneoAndEstadoAprobacion(Torneo torneo, String estadoAprobacion);

    long countByTorneoAndEstadoAprobacion(Torneo torneo, String estadoAprobacion);

    boolean existsByTorneoAndUsuario(Torneo torneo, Usuario usuario);

    boolean existsByTorneoAndEquipo(Torneo torneo, Equipo equipo);

    List<Inscripcion> findByUsuario(Usuario usuario);

    List<Inscripcion> findByEquipo(Equipo equipo);
}