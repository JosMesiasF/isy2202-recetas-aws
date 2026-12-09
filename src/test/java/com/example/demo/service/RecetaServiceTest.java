
package com.example.demo.service;

import com.example.demo.model.Receta;
import com.example.demo.model.Usuario;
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

class RecetaServiceTest {

    private static final String EMAIL = "autor@correo.cl";

    private RecetaRepository recetas;
    private UsuarioRepository usuarios;
    private RecetaService servicio;
    private Usuario autor;

    @BeforeEach
    void configurar() {
        recetas = mock(RecetaRepository.class);
        usuarios = mock(UsuarioRepository.class);
        servicio = new RecetaService(recetas, usuarios);

        autor = new Usuario();
        autor.setId(1L);
        autor.setEmail(EMAIL);
        autor.setNombre("Autor de prueba");

        when(usuarios.findByEmail(EMAIL))
                .thenReturn(Optional.of(autor));

        when(recetas.save(any(Receta.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    private Receta publicar(
            String nombre,
            String ingredientes,
            String instrucciones,
            String tipo,
            String pais,
            Integer tiempo,
            String dificultad,
            String foto,
            String video) {

        return servicio.publicar(
                EMAIL, nombre, ingredientes,
                instrucciones, tipo, pais,
                tiempo, dificultad, foto, video);
    }

    private Receta publicarValida() {
        return publicar(
                "Completo italiano",
                "Pan, tomate, palta",
                "Preparar los ingredientes",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "/img/completo.jpg",
                "https://www.youtube.com/watch?v=123");
    }

    @Test
    void publicarRecetaCorrectamente() {
        Receta receta = publicarValida();

        assertEquals("Completo italiano", receta.getNombre());
        assertEquals("Chile", receta.getPaisOrigen());
        assertEquals(15, receta.getTiempoCoccionMin());
        assertEquals("Baja", receta.getDificultad());
        assertEquals(0, receta.getVisitas());
        assertSame(autor, receta.getAutor());
        assertEquals("/img/completo.jpg",
                receta.getFotografia());

        verify(recetas).save(any(Receta.class));
    }

    @Test
    void publicarRechazaUsuarioInexistente() {
        when(usuarios.findByEmail("desconocido@correo.cl"))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.publicar(
                        "desconocido@correo.cl",
                        "Receta", "Ingredientes",
                        "Instrucciones", "Chilena",
                        "Chile", 15, "Baja", null, null));

        assertEquals(HttpStatus.UNAUTHORIZED,
                error.getStatusCode());

        verify(recetas, never()).save(any());
    }

    @Test
    void obtenerRecetaDelAutorCorrectamente() {
        Receta receta = new Receta();
        receta.setAutor(autor);

        when(recetas.findById(10L))
                .thenReturn(Optional.of(receta));

        assertSame(receta, servicio.recetaPropia(EMAIL, 10L));
    }

    @Test
    void rechazarRecetaInexistente() {
        when(recetas.findById(10L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.recetaPropia(EMAIL, 10L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    @Test
    void impedirEditarRecetaAjena() {
        Usuario otro = new Usuario();
        otro.setEmail("otro@correo.cl");

        Receta receta = new Receta();
        receta.setAutor(otro);

        when(recetas.findById(10L))
                .thenReturn(Optional.of(receta));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.recetaPropia(EMAIL, 10L));

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());
    }

    @Test
    void rechazarRecetaSinAutor() {
        Receta receta = new Receta();

        when(recetas.findById(10L))
                .thenReturn(Optional.of(receta));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.recetaPropia(EMAIL, 10L));

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());
    }

    @Test
    void actualizarRecetaDelAutor() {
        Receta receta = new Receta();
        receta.setAutor(autor);

        when(recetas.findById(10L))
                .thenReturn(Optional.of(receta));

        servicio.actualizar(
                EMAIL, 10L,
                "  Receta actualizada  ",
                "  Ingredientes nuevos  ",
                "  Nuevas instrucciones  ",
                "Chilena", "Chile",
                20, "Media",
                "https://ejemplo.com/foto.jpg",
                "https://ejemplo.com/video");

        assertEquals("Receta actualizada",
                receta.getNombre());
        assertEquals("Ingredientes nuevos",
                receta.getIngredientes());
        assertEquals("Nuevas instrucciones",
                receta.getInstrucciones());
        assertEquals(20, receta.getTiempoCoccionMin());
        assertEquals("Media", receta.getDificultad());
        assertEquals("https://ejemplo.com/foto.jpg",
                receta.getFotografia());

        verify(recetas, never()).save(any());
    }

    @Test
    void rechazarActualizacionDeRecetaAjena() {
        Usuario otro = new Usuario();
        otro.setEmail("otro@correo.cl");

        Receta receta = new Receta();
        receta.setAutor(otro);
        receta.setNombre("Nombre original");

        when(recetas.findById(10L))
                .thenReturn(Optional.of(receta));

        assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(
                        EMAIL, 10L,
                        "Nombre nuevo",
                        "Ingredientes",
                        "Instrucciones",
                        "Chilena", "Chile",
                        15, "Baja", null, null));

        assertEquals("Nombre original",
                receta.getNombre());
    }

    @Test
    void rechazarCamposObligatoriosVacios() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        " ", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15,
                        "Baja", null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "", "Preparar",
                        "Chilena", "Chile", 15,
                        "Baja", null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", null,
                        "Chilena", "Chile", 15,
                        "Baja", null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "", "Chile", 15,
                        "Baja", null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", null, 15,
                        "Baja", null, null));
    }

    @Test
    void rechazarTextosDemasiadoLargos() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "A".repeat(151), "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "A".repeat(4001), "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "A".repeat(8001),
                        "Chilena", "Chile", 15, "Baja",
                        null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "A".repeat(101), "Chile", 15, "Baja",
                        null, null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "A".repeat(101), 15,
                        "Baja", null, null));
    }

    @Test
    void rechazarTiempoInvalido() {
        for (Integer tiempo : new Integer[]{null, 0, 1441}) {
            assertThrows(IllegalArgumentException.class,
                    () -> publicar(
                            "Receta", "Ingredientes", "Preparar",
                            "Chilena", "Chile", tiempo,
                            "Baja", null, null));
        }
    }

    @Test
    void rechazarDificultadInvalida() {
        for (String dificultad :
                new String[]{null, "", "Muy dificil", "baja"}) {

            assertThrows(IllegalArgumentException.class,
                    () -> publicar(
                            "Receta", "Ingredientes", "Preparar",
                            "Chilena", "Chile", 15,
                            dificultad, null, null));
        }
    }

    @Test
    void rechazarImagenConHttp() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        "http://ejemplo.com/foto.jpg", null));
    }

    @Test
    void rechazarVideoLocal() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        null, "/img/video.mp4"));
    }

    @Test
    void rechazarUrlConCredenciales() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        null,
                        "https://usuario:clave@ejemplo.com/video"));
    }

    @Test
    void rechazarUrlDemasiadoLargaOMalformada() {
        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        "https://ejemplo.com/" + "a".repeat(501),
                        null));

        assertThrows(IllegalArgumentException.class,
                () -> publicar(
                        "Receta", "Ingredientes", "Preparar",
                        "Chilena", "Chile", 15, "Baja",
                        "https://[", null));
    }

    @Test
    void permitirImagenYVideoOpcionalesVacios() {
        Receta receta = publicar(
                "Receta", "Ingredientes", "Preparar",
                "Chilena", "Chile", 15,
                "Baja", "  ", "");

        assertNull(receta.getFotografia());
        assertNull(receta.getVideoUrl());
    }
}
