package com.example.gestionTorneos.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gestionTorneos.entity.Inscripcion;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.service.InscripcionServ;

import jakarta.servlet.http.HttpSession;

@Controller 
@RequestMapping("/inscripciones")
public class InscripcionCtrl {
    
    private final InscripcionServ inscripcionServ;

    public InscripcionCtrl(InscripcionServ inscripcionServ){
        
        this.inscripcionServ = inscripcionServ;

    }

    //Recupera el usuario de la sesion actual
    private Usuario obtenerUsuarioSesion(HttpSession sesion){
        return (Usuario) sesion.getAttribute("usuarioSesion");
    }

    //Consulta el historial de inscripciones individuales y equipos del jugador
    @GetMapping("/mis-inscripciones")
    public String verMisInscripciones(HttpSession sesion, Model modelo, RedirectAttributes attrRedireccion){

        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        String rol = (String) sesion.getAttribute("rolUsuario");

        if (!"JUGADOR".equals(rol)) {
            attrRedireccion.addFlashAttribute("mensajeError", "Esta seccion es solo para jugadores");
            return "redirect:/inicio";
        }

        List<Inscripcion> individuales = inscripcionServ.listarMisInscripcionesIndividuales(usuario);
        List<Inscripcion> porEquipos = inscripcionServ.listarInscripcionesDeMisEquipos(usuario);

        modelo.addAttribute("usuario", usuario);
        modelo.addAttribute("rol", rol);
        modelo.addAttribute("inscripcionesIndividuales", individuales);
        modelo.addAttribute("inscripcionesEquipos", porEquipos);

        return "mis-inscripciones";

    }

    //Procesa la solicitud de inscripcion de un jugador individual en un torneo ABIERTO
    @PostMapping("/torneo/{idTorneo}/individual")
    public String inscribirIndividual(@PathVariable("idTorneo") Long idTorneo, HttpSession sesion, RedirectAttributes attrRedireccion) {

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            inscripcionServ.inscribirIndividual(idTorneo, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Solicitud de inscripcion individual enviada. Estado de solicitud: PENDIENTE.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

    //Procesa la solicitud de inscripcion de un equipo, se realiza por su capitan
    @PostMapping("/torneo/{idTorneo}/equipo")
    public String inscribirEquipo(@PathVariable("idTorneo") Long idTorneo, @RequestParam("idEquipo") Long idEquipo, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            inscripcionServ.inscribirEquipo(idTorneo, idEquipo, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Solicitud de inscripción del equipo enviada. Estado de solicitud: PENDIENTE.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        
        }
        return "redirect:/torneos/" + idTorneo;
    }

    //Aprueba o rechaza una solicitud de inscripcion, la cual SOLAMENTE llo realiza el administrador creador
    @PostMapping("/{idInscripcion}/estado")
    public String gestionarEstadoInscripcion(@PathVariable("idInscripcion") Long idInscripcion, @RequestParam("idTorneo") Long idTorneo, @RequestParam("nuevoEstado") String nuevoEstado, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            inscripcionServ.cambiarEstadoAprobacion(idInscripcion, nuevoEstado, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "La solicitud de inscripcion fue marcada como " + nuevoEstado + ".");
        } catch (IllegalArgumentException e){
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

}
