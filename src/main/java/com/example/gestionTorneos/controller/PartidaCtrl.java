package com.example.gestionTorneos.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.gestionTorneos.entity.Partida;
import com.example.gestionTorneos.entity.Usuario;
import com.example.gestionTorneos.service.PartidaServ;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/partidas")
public class PartidaCtrl {
    
    private final PartidaServ partidaServ;

    public PartidaCtrl(PartidaServ partidaServ) {
        this.partidaServ = partidaServ;
    }

    // Recupera el usuario de la sesión actual
    private Usuario obtenerUsuarioSesion(HttpSession sesion) {
        return (Usuario) sesion.getAttribute("usuarioSesion");
    }

    // Verifica si el rol corresponde a ARBITRO
    private boolean esRolArbitro(String rol) {
        return "ARBITRO".equalsIgnoreCase(rol) || "ÁRBITRO".equalsIgnoreCase(rol);
    }

    //Muestra al jugador sus partidas programadas, reportadas y finalizadass
    @GetMapping("/mis-partidas")
    public String verMisPartidas(HttpSession sesion, Model modelo, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        String rol = (String) sesion.getAttribute("rolUsuario");
        
        if (!"JUGADOR".equals(rol)) {
            attrRedireccion.addFlashAttribute("mensajeError", "Esta seccion es exclusiva para jugadores.");
            return "redirect:/inicio";
        }

        List<Partida> misPartidas = partidaServ.listarMisPartidas(usuario);
        modelo.addAttribute("usuario", usuario);
        modelo.addAttribute("rol", rol);
        modelo.addAttribute("partidas", misPartidas);
        
        return "mis-partidas";

    }

    //Le muestra al arbitro todas las partidas por supervisar y validar oficialmente
    @GetMapping("/arbitro")
    public String verPartidasArbitro(HttpSession sesion, Model modelo, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        String rol = (String) sesion.getAttribute("rolUsuario");
        
        if (!esRolArbitro(rol)) {
            attrRedireccion.addFlashAttribute("mensajeError", "Esta seccion es exclusiva para usuarios con rol ÁRBITRO.");
            return "redirect:/inicio";
        }

        List<Partida> partidasAsignadas = partidaServ.listaPartidasPorArbitro(usuario);
        modelo.addAttribute("usuario", usuario);
        modelo.addAttribute("rol", rol);
        modelo.addAttribute("partidas", partidasAsignadas);
        
        return "partidas-arbitro";

    }

    //Genera los enfrentamientos iniciales del torneo, SOLO el administrador puede hacerlp
    @PostMapping("/torneo/{idTorneo}/generar")
    public String generarEnfrentamientos(@PathVariable("idTorneo") Long idTorneo, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            List<Partida> generadas = partidaServ.generarEnfrentamientos(idTorneo, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Se generaron " + generadas.size() + " enfrentamientos y el torneo pasó a estado EN_CURSO.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

    //Genera la siguiente ronda en torneos por eliminacion cuando la ronda actual finaliza
    @PostMapping("/torneo/{idTorneo}/siguiente-ronda")
    public String generarSiguienteRonda(@PathVariable("idTorneo") Long idTorneo, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            List<Partida> nuevas = partidaServ.generarSiguienteRonda(idTorneo, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito", "Siguiente ronda generada con " + nuevas.size() + " nuevos enfrentamientos.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

    //Asigna un arbitro, tambien actualiza la fecha y la hora programada para una paartida
    @PostMapping("/{idPartida}/asignar")
    public String asignarArbitroYFecha(@PathVariable("idPartida") Long idPartida, @RequestParam("idTorneo") Long idTorneo, @RequestParam(value = "idArbitro", required = false) Long idArbitro, @RequestParam(value = "fechaHoraProgramada", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHoraProgramada, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        try {
            partidaServ.asignarArbitroYFecha(idPartida, idArbitro, fechaHoraProgramada, usuario);
            attrRedireccion.addFlashAttribute("mensajeExito",
                    "Programación y árbitro actualizados para la partida #" + idPartida + ".");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/torneos/" + idTorneo;

    }

    //Permite a un jugador reportar el marcador y URL de evidencia de us partida
    @PostMapping("/{idPartida}/reportar")
    public String reportarResultado(@PathVariable("idPartida") Long idPartida, @RequestParam("puntajeLocal") Integer puntajeLocal, @RequestParam("puntajeVisitante") Integer puntajeVisitante, @RequestParam(value = "evidenciaUrl", required = false) String evidenciaUrl, @RequestParam(value = "origen", defaultValue = "mis-partidas") String origen, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        Long idTorneo = null;
        
        try {
            Partida partida = partidaServ.reportarResultado(idPartida, puntajeLocal, puntajeVisitante, evidenciaUrl, usuario);
            idTorneo = partida.getTorneo().getIdTorneo();
            attrRedireccion.addFlashAttribute("mensajeExito", "Marcador reportado correctamente. Pendiente de validación oficial.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            try {
                idTorneo = partidaServ.obtenerPartidaPorId(idPartida).getTorneo().getIdTorneo();
            } catch (Exception ignored) {
            }
        }

        if ("torneo".equals(origen) && idTorneo != null) {
            return "redirect:/torneos/" + idTorneo;
        }
        
        return "redirect:/partidas/mis-partidas";

    }

    //Valida yvuelve oficial el marcador final de una partida, SOLO el arbitro asignado o administrador creador
    @PostMapping("/{idPartida}/validar")
    public String validarResultado(@PathVariable("idPartida") Long idPartida, @RequestParam("puntajeLocal") Integer puntajeLocal, @RequestParam("puntajeVisitante") Integer puntajeVisitante, @RequestParam(value = "idGanadorForzado", required = false) Long idGanadorForzado, @RequestParam(value = "origen", defaultValue = "torneo") String origen, HttpSession sesion, RedirectAttributes attrRedireccion) {
        
        Usuario usuario = obtenerUsuarioSesion(sesion);
        
        if (usuario == null) {
            return "redirect:/iniciar-sesion";
        }

        Long idTorneo = null;

        try {
            Partida partida = partidaServ.validarResultado(idPartida, puntajeLocal, puntajeVisitante, idGanadorForzado, usuario);
            idTorneo = partida.getTorneo().getIdTorneo();
            attrRedireccion.addFlashAttribute("mensajeExito", "Resultado oficial validado y partida marcada como FINALIZADA.");
        } catch (IllegalArgumentException e) {
            attrRedireccion.addFlashAttribute("mensajeError", e.getMessage());
            try {
                idTorneo = partidaServ.obtenerPartidaPorId(idPartida).getTorneo().getIdTorneo();
            } catch (Exception ignored) {
            }
        }

        if ("arbitro".equals(origen)) {
            return "redirect:/partidas/arbitro";
        }

        if (idTorneo != null) {
            return "redirect:/torneos/" + idTorneo;
        }

        return "redirect:/torneos";

    }

}
