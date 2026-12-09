
package com.example.demo.controller;

import com.example.demo.model.Comentario;
import com.example.demo.model.Receta;
import com.example.demo.repository.ComentarioRepository;
import com.example.demo.repository.RecetaRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DetalleRecetaControllerTest {

    private RecetaRepository recetas;
    private ComentarioRepository comentarios;
    private DetalleRecetaController controlador;

    @BeforeEach
    void configurar() {
        recetas = mock(RecetaRepository.class);
        comentarios = mock(ComentarioRepository.class);

        controlador = new DetalleRecetaController(
                recetas,
                comentarios,
                "https://recetas.ejemplo.cl///");
    }

    private Comentario crearComentario(int valoracion) {
        Comentario comentario = new Comentario();
        comentario.setTexto("Comentario de prueba");
        comentario.setValoracion(valoracion);
        return comentario;
    }

    @Test
    void mostrarDetalleConComentariosYPromedio() {
        Receta receta = new Receta();
        receta.setId(7L);
        receta.setNombre("Completo italiano");

        List<Comentario> lista = List.of(
                crearComentario(5),
                crearComentario(4),
                crearComentario(4));

        when(recetas.findById(7L))
                .thenReturn(Optional.of(receta));
        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(lista);

        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.detalle(7L, modelo);

        assertEquals("detalle", vista);
        assertSame(receta, modelo.get("receta"));
        assertSame(lista, modelo.get("comentarios"));
        assertEquals(4.3, modelo.get("promedio"));

        assertEquals(
                "https://recetas.ejemplo.cl/recetas/7",
                modelo.get("enlace"));

        verify(comentarios)
                .findByRecetaIdOrderByIdDesc(7L);
    }

    @Test
    void generarEnlacesParaCompartir() {
        when(recetas.findById(7L))
                .thenReturn(Optional.of(new Receta()));
        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(List.of());

        ExtendedModelMap modelo = new ExtendedModelMap();

        controlador.detalle(7L, modelo);

        String whatsapp = (String) modelo.get("whatsappUrl");
        String facebook = (String) modelo.get("facebookUrl");

        assertTrue(whatsapp.startsWith(
                "https://api.whatsapp.com/send?text="));

        assertTrue(whatsapp.contains(
                "recetas.ejemplo.cl%2Frecetas%2F7"));

        assertTrue(facebook.startsWith(
                "https://www.facebook.com/sharer/sharer.php?u="));

        assertTrue(facebook.contains(
                "recetas.ejemplo.cl%2Frecetas%2F7"));
    }

    @Test
    void mostrarPromedioCeroSinComentarios() {
        when(recetas.findById(7L))
                .thenReturn(Optional.of(new Receta()));

        when(comentarios.findByRecetaIdOrderByIdDesc(7L))
                .thenReturn(List.of());

        ExtendedModelMap modelo = new ExtendedModelMap();

        assertEquals("detalle",
                controlador.detalle(7L, modelo));

        assertEquals(0.0, modelo.get("promedio"));
        assertEquals(List.of(), modelo.get("comentarios"));
    }

    @Test
    void rechazarRecetaInexistente() {
        when(recetas.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.detalle(
                        99L, new ExtendedModelMap()));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(comentarios);
    }
}
