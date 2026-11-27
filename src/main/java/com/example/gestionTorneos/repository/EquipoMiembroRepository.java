package com.example.gestionTorneos.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.EquipoMiembro;
import com.example.gestionTorneos.entity.Usuario;

@Repository
public interface EquipoMiembroRepository extends JpaRepository<EquipoMiembro, Long> {

    List<EquipoMiembro> findByEquipo(Equipo equipo);

    List<EquipoMiembro> findByUsuario(Usuario usuario);

    boolean existsByEquipoAndUsuario(Equipo equipo, Usuario usuario);
}