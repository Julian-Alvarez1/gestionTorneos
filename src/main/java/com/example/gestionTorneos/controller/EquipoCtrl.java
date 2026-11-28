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

import com.example.gestionTorneos.entity.Equipo;
import com.example.gestionTorneos.entity.EquipoMiembro;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.service.EquipoServ;

import jakarta.servlet.http.HttpSession;

@Controller 
@RequestMapping("/equipos") 
public class EquipoCtrl {

    private final EquipoServ equipoServ;

    public EquipoCtrl(EquipoServ equipoServ){
        this.equipoServ = equipoServ;
    }

    //Valida que este acctiva una sesion y que su rol sea JUGADOR
    private Usuario obtenerJugadorSesion(HttpSession sesion){

        Usuario usuario = (Usuario) sesion.getAttribute("usuarioSesion");
        String rol = (String) sesion.getAttribute("rolUsuario");

        if (usuario == null || !"JUGADOR".equals(rol)) {
            return null;
        }

        return usuario;

    }

    //Lista los equipos del jugador. Tambien un formulario para crear una escuadra
    @GetMapping
    public String listarMisEquipos(HttpSession sesion, Model modelo){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        List<EquipoMiembro> misMembresias = equipoServ.listarEquiposPorUsuarios(jugador);
        modelo.addAttribute("usuario", jugador);
        modelo.addAttribute("misMembresias", misMembresias);
        modelo.addAttribute("nuevoEquipo", new Equipo());

        return "equipos";

    }

    //Proceso de creacion de un nuevo equipo. Asignando al jugador como capitan
    @PostMapping("/crear")
    public String crearEquipo(@ModelAttribute("nuevoEquipo") Equipo nuevoEquipo, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            Equipo equipoCreado = equipoServ.crearEquipo(nuevoEquipo, jugador);
            attrRedireccion.addFlashAttribute("mensajeExito", "Equipo creado correctamente");
            return "redirect:/equipos/" + equipoCreado.getIdEquipo();
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/equipos";
        }

    }

    //Muestra detalles del equipo como su lista de miembros. Como capitan podras ver las opciones de gestion
    @GetMapping("/{idEquipo}")
    public String verDetalleEquipo(@PathVariable("idEquipo") Long idEquipo, HttpSession sesion, Model modelo, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            Equipo equipo = equipoServ.obtenerEquipoPorId(idEquipo);
            List<EquipoMiembro> miembros = equipoServ.listarMiembrosEquipo(equipo);
            boolean esCapitan = equipo.getCapitan().getIdUsuario().equals(jugador.getIdUsuario());

            modelo.addAttribute("usuario", jugador);
            modelo.addAttribute("equipo", equipo);
            modelo.addAttribute("miembros", miembros);
            modelo.addAttribute("esCapitan", esCapitan);
            return "equipo-detalle";
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/equipos";
        }

    }

    //Siendo SOLO capitan, podras editar el nombre y la etiqueta del equipo
    @PostMapping("/{idEquipo}/{editar}")
    public String editarEquipo(@PathVariable("idEquipo") Long idEquipo, @RequestParam("nombreEquipo") String nombreEquipo, @RequestParam("etiqueta") String etiqueta, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            equipoServ.editarEquipo(idEquipo, nombreEquipo, etiqueta, jugador);
            attrRedireccion.addFlashAttribute("mensajeExito", "Datos del equipo actualizados");
        } catch (IllegalArgumentException e){
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/equipos/" + idEquipo;

    }

    //Siendo SOLO capitan, podras agregar a un jugador al equipo
    @PostMapping("/{idEquipo}/miembros/agregar")
    public String agregarMiembro(@PathVariable("idEquipo") Long idEquipo, @RequestParam("nombreUsuario") String nombreUsuario, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            equipoServ.agregarMiembro(idEquipo, nombreUsuario, jugador);
            attrRedireccion.addFlashAttribute("mensajeExito", "Jugador incorporado al equipo");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/equipos/" + idEquipo;

    }
    
    //Remuve algun integrante del equipo, SOLO lo realiza el capitan
    @PostMapping("/{idEquipo}/miembros/{idMiembro}/remover")
    public String removerMiembro(@PathVariable("idEquipo") Long idEquipo, @PathVariable("idMiembro") Long idMiembro, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            equipoServ.removerMiembro(idEquipo, idMiembro, jugador);
            attrRedireccion.addFlashAttribute("mensajeExito", "Integrante removido del equipo");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/equipos/" + idEquipo;

    }

    @PostMapping("/{idEquipo}/eliminar")
    public String eliminarEquipo(@PathVariable("idEquipo") Long idEquipo, HttpSession sesion, RedirectAttributes attrRedireccion){

        Usuario jugador = obtenerJugadorSesion(sesion);

        if (jugador == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            equipoServ.eliminarEquipo(idEquipo, jugador);
            attrRedireccion.addFlashAttribute("mensajeExito", "El equipo ha sido eliminado");
            return "redirect:/equipos";
        } catch (IllegalArgumentException e){
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            return "redirect:/equipos/" + idEquipo;
        }

    }
    
}
