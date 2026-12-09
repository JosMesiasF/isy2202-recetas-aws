
package com.example.demo.service;

import com.example.demo.model.Comentario;
import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ComentarioServiceTest {

    private static final Long RECETA_ID = 1L;
    private static final String EMAIL = "usuario@correo.cl";

    private ComentarioRepository comentarios;
    private RecetaRepository recetas;
    private UsuarioRepository usuarios;
    private ComentarioService servicio;

    private Receta receta;
    private Usuario usuario;

    @BeforeEach
    void configurar() {
        comentarios = mock(ComentarioRepository.class);
        recetas = mock(RecetaRepository.class);
        usuarios = mock(UsuarioRepository.class);

        servicio = new ComentarioService(
                comentarios, recetas, usuarios);

        receta = new Receta();
        receta.setId(RECETA_ID);
        receta.setNombre("Completo italiano");

        usuario = new Usuario();
        usuario.setId(2L);
        usuario.setEmail(EMAIL);
    }

    private void prepararDatosExistentes() {
        when(recetas.findById(RECETA_ID))
                .thenReturn(Optional.of(receta));

        when(usuarios.findByEmail(EMAIL))
                .thenReturn(Optional.of(usuario));

        when(comentarios.save(any(Comentario.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void agregarComentarioCorrectamente() {
        prepararDatosExistentes();

        Comentario resultado = servicio.agregar(
                RECETA_ID,
                EMAIL,
                "  Muy buena receta  ",
                5);

        assertEquals("Muy buena receta", resultado.getTexto());
        assertEquals(5, resultado.getValoracion());
        assertSame(receta, resultado.getReceta());
        assertSame(usuario, resultado.getUsuario());

        verify(comentarios).save(any(Comentario.class));
    }

    @Test
    void aceptarValoracionMinima() {
        prepararDatosExistentes();

        Comentario resultado = servicio.agregar(
                RECETA_ID, EMAIL, "Puede mejorar", 1);

        assertEquals(1, resultado.getValoracion());
    }

    @Test
    void aceptarValoracionMaxima() {
        prepararDatosExistentes();

        Comentario resultado = servicio.agregar(
                RECETA_ID, EMAIL, "Excelente", 5);

        assertEquals(5, resultado.getValoracion());
    }

    @Test
    void aceptarComentarioDe500Caracteres() {
        prepararDatosExistentes();

        String texto = "A".repeat(500);

        Comentario resultado = servicio.agregar(
                RECETA_ID, EMAIL, texto, 4);

        assertEquals(500, resultado.getTexto().length());
        assertEquals(texto, resultado.getTexto());
    }

    @Test
    void rechazarComentarioNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, null, 5));

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarComentarioVacio() {
        for (String texto : new String[]{"", "   ", "\n"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> servicio.agregar(
                            RECETA_ID, EMAIL, texto, 5));
        }

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarComentarioDemasiadoLargo() {
        String texto = "A".repeat(501);

        assertThrows(IllegalArgumentException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, texto, 5));

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarValoracionNula() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, "Buena receta", null));

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarValoracionMenorAUno() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, "Buena receta", 0));

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarValoracionMayorACinco() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, "Buena receta", 6));

        verifyNoInteractions(comentarios, recetas, usuarios);
    }

    @Test
    void rechazarRecetaInexistente() {
        when(recetas.findById(RECETA_ID))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, "Muy buena", 5));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(comentarios, usuarios);
    }

    @Test
    void rechazarUsuarioInexistente() {
        when(recetas.findById(RECETA_ID))
                .thenReturn(Optional.of(receta));

        when(usuarios.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.agregar(
                        RECETA_ID, EMAIL, "Muy buena", 5));

        assertEquals(HttpStatus.UNAUTHORIZED,
                error.getStatusCode());

        verify(comentarios, never()).save(any());
    }
}
