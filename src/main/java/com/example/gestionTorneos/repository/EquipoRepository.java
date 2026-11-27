package com.example.gestionTorneos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.Usuario;

@Repository 
public interface EquipoRepository extends JpaRepository<Equipo, Long>{
    
    boolean existsByNombreEquipo(String nombreEquipo);

    boolean existsByEtiqueta(String etiqueta);

    List<Equipo> findByCapitan(Usuario capitan);

}
