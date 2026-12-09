
package com.example.demo.service;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegistroUsuarioServiceTest {

    private UsuarioRepository usuarios;
    private PasswordEncoder encoder;
    private RegistroUsuarioService servicio;

    @BeforeEach
    void configurar() {
        usuarios = mock(UsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
        servicio = new RegistroUsuarioService(usuarios, encoder);
    }

    @Test
    void registrarUsuarioCorrectamente() {
        when(usuarios.findByEmail("jose@correo.cl"))
                .thenReturn(Optional.empty());
        when(encoder.encode("Clave12345"))
                .thenReturn("hash_seguro");
        when(usuarios.saveAndFlush(any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = servicio.registrar(
                "  Jose Mesias  ",
                "  JOSE@CORREO.CL  ",
                "Clave12345"
        );

        assertEquals("Jose Mesias", resultado.getNombre());
        assertEquals("jose@correo.cl", resultado.getEmail());
        assertEquals("hash_seguro", resultado.getPasswordHash());
        assertEquals("ROLE_USER", resultado.getRol());

        verify(encoder).encode("Clave12345");
        verify(usuarios).saveAndFlush(any(Usuario.class));
    }

    @Test
    void rechazarNombreDemasiadoCorto() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jo", "jose@correo.cl", "Clave12345"));

        verifyNoInteractions(usuarios, encoder);
    }

    @Test
    void rechazarNombreVacioONulo() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        null, "jose@correo.cl", "Clave12345"));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "   ", "jose@correo.cl", "Clave12345"));
    }

    @Test
    void rechazarNombreDemasiadoLargo() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "A".repeat(101),
                        "jose@correo.cl",
                        "Clave12345"));
    }

    @Test
    void rechazarCorreoInvalido() {
        String[] correosInvalidos = {
                null,
                "",
                "correoSinArroba",
                "@correo.cl",
                "jose@correo",
                "jose@@correo.cl",
                "jose@.cl",
                "jose@correo.",
                "jose @correo.cl"
        };

        for (String correo : correosInvalidos) {
            assertThrows(IllegalArgumentException.class,
                    () -> servicio.registrar(
                            "Jose Mesias", correo, "Clave12345"));
        }
    }

    @Test
    void rechazarCorreoDemasiadoLargo() {
        String correo = "a".repeat(145) + "@correo.cl";

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias", correo, "Clave12345"));
    }

    @Test
    void rechazarContrasenaCorta() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias", "jose@correo.cl", "123"));
    }

    @Test
    void rechazarContrasenaNulaOLarga() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias", "jose@correo.cl", null));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias",
                        "jose@correo.cl",
                        "A".repeat(73)));
    }

    @Test
    void rechazarCorreoYaRegistrado() {
        when(usuarios.findByEmail("jose@correo.cl"))
                .thenReturn(Optional.of(new Usuario()));

        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias",
                        "jose@correo.cl",
                        "Clave12345"));

        verify(usuarios, never())
                .saveAndFlush(any(Usuario.class));
    }

    @Test
    void manejarCorreoDuplicadoEnBaseDeDatos() {
        when(usuarios.findByEmail("jose@correo.cl"))
                .thenReturn(Optional.empty());

        when(encoder.encode(anyString()))
                .thenReturn("hash_seguro");

        when(usuarios.saveAndFlush(any(Usuario.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Correo duplicado"));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> servicio.registrar(
                        "Jose Mesias",
                        "jose@correo.cl",
                        "Clave12345"));

        assertInstanceOf(
                DataIntegrityViolationException.class,
                error.getCause());
    }
}
