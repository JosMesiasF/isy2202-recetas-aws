
package com.example.demo.controller;

import com.example.demo.model.Usuario;
import com.example.demo.service.RegistroUsuarioService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegistroApiControllerTest {

    private RegistroUsuarioService servicio;
    private RegistroApiController controlador;

    @BeforeEach
    void configurar() {
        servicio = mock(RegistroUsuarioService.class);
        controlador = new RegistroApiController(servicio);
    }

    @Test
    void registrarUsuarioCorrectamente() {
        Usuario usuario = new Usuario();
        usuario.setEmail("nuevo@correo.cl");

        when(servicio.registrar(
                "Nuevo Usuario",
                "nuevo@correo.cl",
                "Clave12345"))
                .thenReturn(usuario);

        RegistroApiController.RegistroRequest datos = new RegistroApiController.RegistroRequest(
                "Nuevo Usuario",
                "nuevo@correo.cl",
                "Clave12345");

        Map<String, String> respuesta = controlador.registrar(datos);

        assertEquals("Usuario registrado",
                respuesta.get("mensaje"));

        assertEquals("nuevo@correo.cl",
                respuesta.get("email"));

        verify(servicio).registrar(
                "Nuevo Usuario",
                "nuevo@correo.cl",
                "Clave12345");
    }

    @Test
    void rechazarRegistroConDatosInvalidos() {
        when(servicio.registrar(
                "Jo",
                "correo-invalido",
                "123"))
                .thenThrow(new IllegalArgumentException(
                        "Datos invalidos"));

        RegistroApiController.RegistroRequest datos = new RegistroApiController.RegistroRequest(
                "Jo",
                "correo-invalido",
                "123");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.registrar(datos));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }
}
