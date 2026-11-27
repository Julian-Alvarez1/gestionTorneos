package com.example.gestionTorneos.service;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.gestionTorneos.entity.Rol;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.repository.RolRepository;
import com.example.gestionTorneos.repository.UsuarioRepository;

@Service 
public class UsuarioServ {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final BCryptPasswordEncoder codificadorContra;

    public UsuarioServ(UsuarioRepository usuarioRepo, RolRepository rolRepo){
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.codificadorContra = new BCryptPasswordEncoder();
    }

    public Usuario registrarJugador(Usuario user){
        if (usuarioRepo.existsByNombreUsuario(user.getNombreUsuario())) {
            throw new IllegalArgumentException("El nombre de usuario ya esta en uso");
        }

        if (usuarioRepo.existsByCorreo(user.getCorreo())) {
            throw new IllegalArgumentException("El correo electronico ya esta registrado");
        }

        Rol rolJugador = rolRepo.findByNombreRol("JUGADOR").orElseThrow(() -> new IllegalStateException("El rol JUGADOR no existe en la base de datos."));

        user.setContrasena(codificadorContra.encode(user.getContrasena()));
        user.setRol(rolJugador);
        user.setEstado(true);
        user.setFechaRegistro(LocalDateTime.now());

        return usuarioRepo.save(user);
    }

    public Usuario autenticarUsuario(String correo, String contrasenaPlana){
        Optional<Usuario> usuarioEncontrado = usuarioRepo.findByCorreo(correo);

        if (usuarioEncontrado.isEmpty()) {
            throw new IllegalArgumentException("Correo o Contraseña incorrectos");
        }

        Usuario usuario = usuarioEncontrado.get();

        if (Boolean.FALSE.equals(usuario.getEstado())) {
            throw new IllegalArgumentException("La cuenta de usuario se encuentra inactiva");
        }

        if (!codificadorContra.matches(contrasenaPlana, usuario.getContrasena())) {
            throw new  IllegalArgumentException("Correo o Contraseña incorrectos");
        }

        return usuario;
    }
    
}
