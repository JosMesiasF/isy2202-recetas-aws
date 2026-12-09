
package com.example.demo.controller;

import com.example.demo.service.ComentarioService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComentarioControllerTest {

    private ComentarioService servicio;
    private Authentication auth;
    private ComentarioController controlador;

    @BeforeEach
    void configurar() {
        servicio = mock(ComentarioService.class);
        auth = mock(Authentication.class);

        controlador = new ComentarioController(servicio);

        when(auth.getName())
                .thenReturn("usuario@correo.cl");
    }

    @Test
    void agregarComentarioCorrectamente() {
        String resultado = controlador.agregar(
                7L,
                "Excelente receta",
                5,
                auth);

        assertEquals(
                "redirect:/recetas/7#comentarios",
                resultado);

        verify(servicio).agregar(
                7L,
                "usuario@correo.cl",
                "Excelente receta",
                5);
    }

    @Test
    void propagarErrorDeComentarioInvalido() {
        when(servicio.agregar(
                7L,
                "usuario@correo.cl",
                "",
                5))
                .thenThrow(new IllegalArgumentException(
                        "Comentario invalido"));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> controlador.agregar(
                        7L,
                        "",
                        5,
                        auth));

        assertEquals(
                "Comentario invalido",
                error.getMessage());

        verify(servicio).agregar(
                7L,
                "usuario@correo.cl",
                "",
                5);
    }
}
