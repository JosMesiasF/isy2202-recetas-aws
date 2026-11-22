package com.example.demo.service;

import com.example.demo.model.Comentario;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ComentarioService {
    private final ComentarioRepository comentarios;
    private final RecetaRepository recetas;
    private final UsuarioRepository usuarios;

    public ComentarioService(ComentarioRepository comentarios, RecetaRepository recetas,
            UsuarioRepository usuarios) {
        this.comentarios = comentarios;
        this.recetas = recetas;
        this.usuarios = usuarios;
    }

    @Transactional
    public Comentario agregar(Long recetaId, String email, String texto, Integer valoracion) {
        if (texto == null || texto.isBlank() || texto.trim().length() > 500) {
            throw new IllegalArgumentException("El comentario debe tener entre 1 y 500 caracteres");
        }
        if (valoracion == null || valoracion < 1 || valoracion > 5) {
            throw new IllegalArgumentException("La valoración debe ser entre 1 y 5 estrellas");
        }
        var receta = recetas.findById(recetaId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receta no encontrada"));
        var usuario = usuarios.findByEmail(email).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
        Comentario comentario = new Comentario();
        comentario.setReceta(receta);
        comentario.setUsuario(usuario);
        comentario.setTexto(texto.trim());
        comentario.setValoracion(valoracion);
        return comentarios.save(comentario);
    }
}
