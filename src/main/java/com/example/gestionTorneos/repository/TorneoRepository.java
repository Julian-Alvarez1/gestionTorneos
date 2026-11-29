package com.example.gestionTorneos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;

@Repository
public interface TorneoRepository extends JpaRepository<Torneo, Long> {

    List<Torneo> findByAdministrador(Usuario administrador);

    List<Torneo> findByEstado(String estado);

    List<Torneo> findAllByOrderByFechaInicio();

}