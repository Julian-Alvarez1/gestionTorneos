package com.example.gestionTorneos.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gestionTorneos.entity.Torneo;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.service.TorneoServ;

import jakarta.servlet.http.HttpSession;

@Controller 
@RequestMapping("/torneos")
public class TorneoCtrl {
    
    private final TorneoServ torneoServ;

    public TorneoCtrl(TorneoServ torneoServ){
        this.torneoServ = torneoServ;
    }

    //Recupera el usuario de la sesion actual
    private Usuario obtenerUsuarioSesion(HttpSession sesion){
        return (Usuario) sesion.getAttribute("usuarioSesion");
    }

    //Verifica si el usuario en sesion es ADMINISTRADOR
    private boolean esAdministrador(HttpSession sesion){

        String rol = (String) sesion.getAttribute("rolUsuario");
        return "ADMINISTRADOR".equals(rol);

    }

    /*
        Lista los torneos segun su rol
        ADMINISTRADOR: puede visualizar sus torneos creados y el formulario de nueva convocatoeia
        JUGADOR / ARBITRO: pueden visualizar los torneos ABIERTOS disponibles
    */

    @GetMapping 
    public String listarTorneos(HttpSession sesion, Model modelo){

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        String rol = (String) sesion.getAttribute("rolUsuario");
        List<Torneo> torneos;

        if ("ADMINISTRADOR".equals(rol)) {
            torneos = torneoServ.listarTorneosPorAdmin(usuario);
            modelo.addAttribute("nuevoTorneo", new Torneo());
        } else {
            torneos = torneoServ.listarTorneosAbiertos();
        }

        modelo.addAttribute("usuario", usuario);
        modelo.addAttribute("rol", rol);
        modelo.addAttribute("torneos", torneos);

        return "torneos";

    }

    //Procesa la creacion de una nueva convocatoria, solo ADMINISTRADOR
    @PostMapping("/crear")
    public String crearTorneo(@ModelAttribute("nuevoTorneo") Torneo nuevoTorneo, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        if (!esAdministrador(sesion)) {
            attrRedireccion.addFlashAttribute("mensajeError", "No tienes permisos para crear torneos");
            return "redirect:/torneos";
        }

        try {
            Torneo torneoCreado = torneoServ.crearTorneo(nuevoTorneo, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Torneo creado y abierto correctamente");
            return "redirect:/torneos/" + torneoCreado.getIdTorneo();
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/torneos";
        }

    }

    //Muestra los detalles de un torneo y habilita la edicion de este mismo SOLO si es el administrador creador
    @GetMapping("/{idTorneo}")
    public String verDetalleTorneo(@PathVariable("idTorneo") Long idTorneo, HttpSession sesion, Model modelo, RedirectAttributes attrRedireccion){

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            Torneo torneo = torneoServ.obteneTorneoPorId(idTorneo);
            String rol = (String) sesion.getAttribute("rolUsuario");
            boolean esCreador = "ADMINISTRADOR".equals(rol) && torneo.getAdministrador().getIdUsuario().equals(usuario.getIdUsuario());
            modelo.addAttribute("usuario", usuario);
            modelo.addAttribute("rol", rol);
            modelo.addAttribute("torneo", torneo);
            modelo.addAttribute("esCreador", esCreador);
            
            return "torneo-detalle";
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/torneos";
        }

    }

    //Actualiza la configuracion de un torneo, SOLO si es el administrador creador
    @PostMapping("/{idTorneo}/editar")
    public String editarTorneo(@PathVariable("idTorneo") Long idTorneo, @ModelAttribute Torneo datosActualizados, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario usuario = obtenerUsuarioSesion(sesion);

        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        if (!esAdministrador(sesion)) {
            attrRedireccion.addFlashAttribute("mensajeError", "No tienes permisos para editar torneos");
            return "redirect:/torneos/" + idTorneo;
        }

        try {
            torneoServ.editarTorneo(idTorneo, datosActualizados, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Configuracion del torneo actualizada");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

    @PostMapping("/{idTorneo}/estado")
    public String cambiarEstadoTorneo(@PathVariable("idTorneo") Long idTorneo, @RequestParam("nuevoEstado") String nuevoEstado, HttpSession sesion, RedirectAttributes attrRedireccion) {

        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        if (!esAdministrador(sesion)) {
            attrRedireccion.addFlashAttribute("mensajeError", "No tienes permisos para cambiar el estado del torneo");
            return "redirect:/torneos/" + idTorneo;
        }

        try {
            torneoServ.cambiarEstadoTorneo(idTorneo, nuevoEstado, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Estado del torneo actualizado a " + nuevoEstado + ".");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

}
