
package com.example.demo.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private AuthenticationManager authenticationManager;
    private JwtEncoder jwtEncoder;
    private AuthController controlador;

    @BeforeEach
    void configurar() {
        authenticationManager = mock(AuthenticationManager.class);
        jwtEncoder = mock(JwtEncoder.class);
        controlador = new AuthController(
                authenticationManager, jwtEncoder);
    }

    private void prepararAutenticacion(String rol) {
        Authentication autenticado = new UsernamePasswordAuthenticationToken(
                "usuario@correo.cl",
                null,
                List.of(new SimpleGrantedAuthority(rol)));

        when(authenticationManager.authenticate(
                any(Authentication.class)))
                .thenReturn(autenticado);

        Jwt token = mock(Jwt.class);
        when(token.getTokenValue())
                .thenReturn("token-prueba");

        when(jwtEncoder.encode(
                any(JwtEncoderParameters.class)))
                .thenReturn(token);
    }

    @Test
    void iniciarSesionComoAdministrador() {
        prepararAutenticacion("ROLE_ADMIN");

        ResponseEntity<?> respuesta = controlador.login(
                new AuthController.LoginRequest(
                        "usuario@correo.cl", "Clave12345"));

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertInstanceOf(Map.class, respuesta.getBody());

        Map<?, ?> datos = (Map<?, ?>) respuesta.getBody();

        assertEquals("token-prueba", datos.get("token"));
        assertEquals("Bearer", datos.get("tokenType"));
        assertEquals(3600, datos.get("expiresIn"));
        assertEquals("ROLE_ADMIN", datos.get("rol"));

        verify(jwtEncoder).encode(
                any(JwtEncoderParameters.class));
    }

    @Test
    void iniciarSesionComoUsuarioNormal() {
        prepararAutenticacion("ROLE_USER");

        ResponseEntity<?> respuesta = controlador.login(
                new AuthController.LoginRequest(
                        "usuario@correo.cl", "Clave12345"));

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        Map<?, ?> datos = (Map<?, ?>) respuesta.getBody();

        assertEquals("ROLE_USER", datos.get("rol"));
        assertEquals("token-prueba", datos.get("token"));
    }

    @Test
    void rechazarCredencialesIncorrectas() {
        when(authenticationManager.authenticate(
                any(Authentication.class)))
                .thenThrow(new BadCredentialsException(
                        "Credenciales invalidas"));

        ResponseEntity<?> respuesta = controlador.login(
                new AuthController.LoginRequest(
                        "usuario@correo.cl", "Incorrecta"));

        assertEquals(HttpStatus.UNAUTHORIZED,
                respuesta.getStatusCode());

        Map<?, ?> datos = (Map<?, ?>) respuesta.getBody();

        assertEquals("Credenciales incorrectas",
                datos.get("error"));

        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void rechazarAutenticacionSinRol() {
        Authentication autenticado = new UsernamePasswordAuthenticationToken(
                "usuario@correo.cl",
                null,
                List.of(new SimpleGrantedAuthority(
                        "PERMISO_LECTURA")));

        when(authenticationManager.authenticate(
                any(Authentication.class)))
                .thenReturn(autenticado);

        assertThrows(NoSuchElementException.class,
                () -> controlador.login(
                        new AuthController.LoginRequest(
                                "usuario@correo.cl",
                                "Clave12345")));

        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void verificarInformacionDelToken() {
        Jwt jwt = mock(Jwt.class);

        when(jwt.getSubject())
                .thenReturn("usuario@correo.cl");

        when(jwt.getClaimAsString("rol"))
                .thenReturn("ROLE_USER");

        Map<String, String> resultado = controlador.verificar(jwt);

        assertEquals("usuario@correo.cl",
                resultado.get("email"));

        assertEquals("ROLE_USER",
                resultado.get("rol"));
    }

    @Test
    void obtenerInformacionDeAdministrador() {
        Jwt jwt = mock(Jwt.class);

        when(jwt.getSubject())
                .thenReturn("admin@correo.cl");

        Map<String, String> resultado = controlador.administrador(jwt);

        assertEquals("Acceso autorizado",
                resultado.get("mensaje"));

        assertEquals("admin@correo.cl",
                resultado.get("usuario"));
    }
}
