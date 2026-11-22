package com.example.demo.controller;

import com.example.demo.service.ComentarioService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

@Controller
public class ComentarioController {
    private final ComentarioService servicio;

    public ComentarioController(ComentarioService servicio) {
        this.servicio = servicio;
    }

    @PostMapping("/recetas/{id}/comentarios")
    public String agregar(@PathVariable Long id, @RequestParam String texto,
            @RequestParam Integer valoracion, Authentication auth) {
        servicio.agregar(id, auth.getName(), texto, valoracion);
        return "redirect:/recetas/" + id + "#comentarios";
    }
}
