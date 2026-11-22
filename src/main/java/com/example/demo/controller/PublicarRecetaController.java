package com.example.demo.controller;

import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;
import com.example.demo.service.RecetaService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicarRecetaController {
    private final RecetaService servicio;
    private final RecetaRepository recetas;
    private final UsuarioRepository usuarios;

    public PublicarRecetaController(RecetaService servicio, RecetaRepository recetas, UsuarioRepository usuarios) {
        this.servicio = servicio;
        this.recetas = recetas;
        this.usuarios = usuarios;
    }

    @GetMapping("/recetas/nueva")
    public String formulario() {
        return "publicar";
    }

    @PostMapping("/recetas/nueva")
    public String publicar(@RequestParam String nombre, @RequestParam String ingredientes,
                           @RequestParam String instrucciones, @RequestParam String tipoCocina,
                           @RequestParam String paisOrigen, @RequestParam Integer tiempoCoccionMin,
                           @RequestParam String dificultad,
                           @RequestParam(defaultValue = "") String fotografia,
                           @RequestParam(defaultValue = "") String videoUrl,
                           Authentication auth, Model model) {
        try {
            var receta = servicio.publicar(auth.getName(), nombre, ingredientes, instrucciones,
                tipoCocina, paisOrigen, tiempoCoccionMin, dificultad, fotografia, videoUrl);
            return "redirect:/recetas/" + receta.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            return "publicar";
        }
    }

    @GetMapping("/recetas/mias")
    public String mias(Authentication auth, Model model) {
        var usuario = usuarios.findByEmail(auth.getName()).orElseThrow();
        model.addAttribute("misRecetas", recetas.findByAutorIdOrderByIdDesc(usuario.getId()));
        return "mis-recetas";
    }

    // Editar todos los campos. La propiedad se comprueba en el servicio para GET y POST.
    @GetMapping("/recetas/{id}/editar")
    public String formularioEditar(@PathVariable Long id, Authentication auth, Model model) {
        model.addAttribute("receta", servicio.recetaPropia(auth.getName(), id));
        return "editar-multimedia";
    }

    @PostMapping("/recetas/{id}/editar")
    public String guardarEdicion(@PathVariable Long id,
                                 @RequestParam String nombre,
                                 @RequestParam String ingredientes,
                                 @RequestParam String instrucciones,
                                 @RequestParam String tipoCocina,
                                 @RequestParam String paisOrigen,
                                 @RequestParam Integer tiempoCoccionMin,
                                 @RequestParam String dificultad,
                                 @RequestParam(defaultValue = "") String fotografia,
                                 @RequestParam(defaultValue = "") String videoUrl,
                                 Authentication auth, Model model) {
        try {
            servicio.actualizar(auth.getName(), id, nombre, ingredientes, instrucciones,
                tipoCocina, paisOrigen, tiempoCoccionMin, dificultad, fotografia, videoUrl);
            return "redirect:/recetas/" + id;
        } catch (IllegalArgumentException ex) {
            model.addAttribute("receta", servicio.recetaPropia(auth.getName(), id));
            model.addAttribute("error", ex.getMessage());
            return "editar-multimedia";
        }
    }

    // Mantiene el enlace anterior para quien tuviera guardada la URL.
    @GetMapping("/recetas/{id}/multimedia")
    public String redirigirEdicionAnterior(@PathVariable Long id, Authentication auth) {
        servicio.recetaPropia(auth.getName(), id);
        return "redirect:/recetas/" + id + "/editar";
    }
}
