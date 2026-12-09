
package com.example.demo.config;

import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DatosInicialesConfigTest {

    private DatosInicialesConfig configuracion;
    private UsuarioRepository repositorio;
    private PasswordEncoder encoder;

    @BeforeEach
    void configurar() {
        configuracion = new DatosInicialesConfig();
        repositorio = mock(UsuarioRepository.class);
        encoder = mock(PasswordEncoder.class);
    }

    @Test
    void cifrarContrasenaConBCrypt() {
        PasswordEncoder bcrypt = configuracion.passwordEncoder();

        String hash = bcrypt.encode("ClaveDePrueba123");

        assertNotEquals("ClaveDePrueba123", hash);
        assertTrue(bcrypt.matches(
                "ClaveDePrueba123", hash));
        assertFalse(bcrypt.matches(
                "ClaveIncorrecta", hash));
    }

    @Test
    void crearTresUsuariosIniciales() throws Exception {
        when(repositorio.findByEmail(anyString()))
                .thenReturn(Optional.empty());

        when(encoder.encode(anyString()))
                .thenAnswer(inv -> "hash-" + inv.getArgument(0, String.class));

        CommandLineRunner runner = configuracion.cargarUsuarios(
                repositorio,
                encoder,
                "ClaveAdmin123",
                "ClaveUsuario123",
                "ClaveUsuario456");

        runner.run(new String[0]);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);

        verify(repositorio, times(3))
                .save(captor.capture());

        List<Usuario> usuarios = captor.getAllValues();

        assertEquals("admin@recetas.local",
                usuarios.get(0).getEmail());
        assertEquals("ROLE_ADMIN",
                usuarios.get(0).getRol());

        assertEquals("usuario1@recetas.local",
                usuarios.get(1).getEmail());
        assertEquals("ROLE_USER",
                usuarios.get(1).getRol());

        assertEquals("usuario2@recetas.local",
                usuarios.get(2).getEmail());
        assertEquals("ROLE_USER",
                usuarios.get(2).getRol());

        assertEquals("hash-ClaveAdmin123",
                usuarios.get(0).getPasswordHash());

        verify(encoder, times(3))
                .encode(anyString());
    }

    @Test
    void evitarDuplicarUsuariosExistentes() throws Exception {
        when(repositorio.findByEmail(anyString()))
                .thenReturn(Optional.of(new Usuario()));

        CommandLineRunner runner = configuracion.cargarUsuarios(
                repositorio,
                encoder,
                "ClaveAdmin123",
                "ClaveUsuario123",
                "ClaveUsuario456");

        runner.run(new String[0]);

        verify(repositorio, never())
                .save(any(Usuario.class));

        verifyNoInteractions(encoder);
    }

    @Test
    void crearSoloUsuariosFaltantes() throws Exception {
        when(repositorio.findByEmail("admin@recetas.local"))
                .thenReturn(Optional.of(new Usuario()));

        when(repositorio.findByEmail("usuario1@recetas.local"))
                .thenReturn(Optional.empty());

        when(repositorio.findByEmail("usuario2@recetas.local"))
                .thenReturn(Optional.empty());

        when(encoder.encode(anyString()))
                .thenReturn("hash-prueba");

        CommandLineRunner runner = configuracion.cargarUsuarios(
                repositorio,
                encoder,
                "ClaveAdmin123",
                "ClaveUsuario123",
                "ClaveUsuario456");

        runner.run(new String[0]);

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);

        verify(repositorio, times(2))
                .save(captor.capture());

        List<Usuario> creados = captor.getAllValues();

        assertEquals("usuario1@recetas.local",
                creados.get(0).getEmail());

        assertEquals("usuario2@recetas.local",
                creados.get(1).getEmail());

        verify(encoder, never())
                .encode("ClaveAdmin123");
    }
}
