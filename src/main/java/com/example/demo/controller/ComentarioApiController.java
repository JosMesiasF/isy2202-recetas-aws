package com.example.demo.controller;

import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.service.ComentarioService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/recetas")
public class ComentarioApiController {
    private final ComentarioService servicio;
    private final ComentarioRepository comentarios;
    private final RecetaRepository recetas;

    ComentarioApiController(ComentarioService servicio, ComentarioRepository comentarios,
            RecetaRepository recetas) {
        this.servicio = servicio;
        this.comentarios = comentarios;
        this.recetas = recetas;
    }

    public record ComentarioRequest(String texto, Integer valoracion) {
    }

    public record ComentarioRespuesta(String usuario, String texto, Integer valoracion) {
    }

    @GetMapping("/{id}/comentarios")
    public List<ComentarioRespuesta> listar(@PathVariable Long id) {
        if (!recetas.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Receta no encontrada");
        }
        return comentarios.findByRecetaIdOrderByIdDesc(id).stream()
                .map(c -> new ComentarioRespuesta(c.getUsuario().getNombre(), c.getTexto(), c.getValoracion()))
                .toList();
    }

    @PostMapping("/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioRespuesta agregar(@PathVariable Long id,
            @RequestBody ComentarioRequest datos, @AuthenticationPrincipal Jwt jwt) {
        try {
            var c = servicio.agregar(id, jwt.getSubject(), datos.texto(), datos.valoracion());
            return new ComentarioRespuesta(c.getUsuario().getNombre(), c.getTexto(), c.getValoracion());
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }
}
