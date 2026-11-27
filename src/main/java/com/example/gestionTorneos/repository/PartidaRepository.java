package com.example.gestionTorneos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.gestionTorneos.entity.Inscripcion;
import com.example.gestionTorneos.entity.Partida;
import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;

@Repository
public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findByTorneoOrderByNumeroRondaAsc(Torneo torneo);

    List<Partida> findByTorneoAndNumeroRonda(Torneo torneo, Integer numeroRonda);

    List<Partida> findByArbitro(Usuario arbitro);

    List<Partida> findByCompetidorLocalOrCompetidorVisitante(Inscripcion local, Inscripcion visitante);
}