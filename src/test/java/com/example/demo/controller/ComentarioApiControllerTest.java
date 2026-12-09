
package com.example.demo.controller;

import com.example.demo.model.Comentario;
import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.service.ComentarioService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComentarioApiControllerTest {

    private ComentarioService servicio;
    private ComentarioRepository comentarios;
    private RecetaRepository recetas;
    private ComentarioApiController controlador;

    @BeforeEach
    void configurar() {
        servicio = mock(ComentarioService.class);
        comentarios = mock(ComentarioRepository.class);
        recetas = mock(RecetaRepository.class);

        controlador = new ComentarioApiController(
                servicio, comentarios, recetas);
    }

    private Comentario comentarioEjemplo() {
        Usuario usuario = new Usuario();
        usuario.setNombre("Jose");

        Comentario comentario = new Comentario();
        comentario.setUsuario(usuario);
        comentario.setTexto("Excelente receta");
        comentario.setValoracion(5);
        comentario.setReceta(new Receta());

        return comentario;
    }

    @Test
    void listarComentariosDeUnaReceta() {
        when(recetas.existsById(7L)).thenReturn(true);

        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(List.of(comentarioEjemplo()));

        var resultado = controlador.listar(7L);

        assertEquals(1, resultado.size());
        assertEquals("Jose", resultado.get(0).usuario());
        assertEquals("Excelente receta",
                resultado.get(0).texto());
        assertEquals(5, resultado.get(0).valoracion());
    }

    @Test
    void listarRecetaSinComentarios() {
        when(recetas.existsById(7L)).thenReturn(true);

        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(List.of());

        assertTrue(controlador.listar(7L).isEmpty());
    }

    @Test
    void rechazarComentariosDeRecetaInexistente() {
        when(recetas.existsById(99L)).thenReturn(false);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.listar(99L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(comentarios);
    }

    @Test
    void agregarComentarioMedianteApi() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("jose@correo.cl");

        when(servicio.agregar(
                7L, "jose@correo.cl",
                "Excelente receta", 5))
                .thenReturn(comentarioEjemplo());

        var datos = new ComentarioApiController.ComentarioRequest(
                "Excelente receta", 5);

        var respuesta = controlador.agregar(7L, datos, jwt);

        assertEquals("Jose", respuesta.usuario());
        assertEquals("Excelente receta", respuesta.texto());
        assertEquals(5, respuesta.valoracion());

        verify(servicio).agregar(
                7L, "jose@correo.cl",
                "Excelente receta", 5);
    }

    @Test
    void rechazarComentarioInvalidoMedianteApi() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("jose@correo.cl");

        when(servicio.agregar(
                7L, "jose@correo.cl", "", 5))
                .thenThrow(new IllegalArgumentException(
                        "Comentario invalido"));

        var datos = new ComentarioApiController.ComentarioRequest(
                "", 5);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.agregar(7L, datos, jwt));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }
}
