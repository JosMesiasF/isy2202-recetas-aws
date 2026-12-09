
package com.example.demo.controller;

import com.example.demo.model.Receta;
import com.example.demo.repository.RecetaRepository;
import com.example.demo.service.RecetaService;
import jakarta.persistence.criteria.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecetaApiControllerTest {

    private RecetaRepository recetas;
    private RecetaService servicio;
    private RecetaApiController controlador;

    @BeforeEach
    void configurar() {
        recetas = mock(RecetaRepository.class);
        servicio = mock(RecetaService.class);
        controlador = new RecetaApiController(recetas, servicio);
    }

    private Receta recetaEjemplo() {
        Receta r = new Receta();
        r.setId(7L);
        r.setNombre("Completo italiano");
        r.setTipoCocina("Chilena");
        r.setPaisOrigen("Chile");
        r.setIngredientes("Pan y palta");
        r.setInstrucciones("Preparar");
        r.setTiempoCoccionMin(15);
        r.setDificultad("Baja");
        r.setFotografia("https://ejemplo.cl/foto.jpg");
        r.setVideoUrl("https://ejemplo.cl/video");
        return r;
    }

    @Test
    void listarRecetasPublicas() {
        when(recetas.findAll(Sort.by("nombre").ascending()))
                .thenReturn(List.of(recetaEjemplo()));

        var resultado = controlador.listar();

        assertEquals(1, resultado.size());
        assertEquals(7L, resultado.get(0).id());
        assertEquals("Completo italiano",
                resultado.get(0).nombre());
        assertEquals("Chile", resultado.get(0).paisOrigen());
        assertEquals("Baja", resultado.get(0).dificultad());

        verify(recetas).findAll(
                Sort.by("nombre").ascending());
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    private Specification<Receta> capturarFiltros() {
        ArgumentCaptor<Specification> captor = ArgumentCaptor.forClass(Specification.class);

        verify(recetas).findAll(
                captor.capture(),
                eq(Sort.by("nombre").ascending()));

        return captor.getValue();
    }

    @Test
    @SuppressWarnings("unchecked")
    void buscarRecetasConTodosLosFiltros() {
        when(recetas.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of(recetaEjemplo()));

        var resultado = controlador.buscar(
                " Completo ",
                " Chilena ",
                " Palta ",
                " Chile ",
                " Baja ");

        assertEquals(1, resultado.size());
        assertEquals("Completo italiano",
                resultado.get(0).nombre());

        Specification<Receta> filtros = capturarFiltros();

        Root<Receta> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        Path<String> campo = mock(Path.class);
        Expression<String> minusculas = mock(Expression.class);

        when(root.<String>get(anyString())).thenReturn(campo);
        when(cb.lower(campo)).thenReturn(minusculas);

        filtros.toPredicate(root, query, cb);

        verify(cb).like(minusculas, "%completo%");
        verify(cb).like(minusculas, "%chilena%");
        verify(cb).like(minusculas, "%palta%");
        verify(cb).like(minusculas, "%chile%");
        verify(cb).equal(minusculas, "baja");
    }

    @Test
    @SuppressWarnings("unchecked")
    void buscarRecetasSinFiltros() {
        when(recetas.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of());

        var resultado = controlador.buscar(
                "", "", "", "", "");

        assertTrue(resultado.isEmpty());

        Specification<Receta> filtros = capturarFiltros();

        Root<Receta> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        assertDoesNotThrow(
                () -> filtros.toPredicate(root, query, cb));
    }

    @Test
    void obtenerDetalleDeReceta() {
        when(recetas.findById(7L))
                .thenReturn(Optional.of(recetaEjemplo()));

        var resultado = controlador.detalle(7L);

        assertEquals(7L, resultado.id());
        assertEquals("Completo italiano", resultado.nombre());
        assertEquals("Pan y palta", resultado.ingredientes());
        assertEquals("Preparar", resultado.instrucciones());
        assertEquals(15, resultado.tiempoCoccionMin());
        assertEquals("https://ejemplo.cl/video",
                resultado.videoUrl());
    }

    @Test
    void rechazarDetalleDeRecetaInexistente() {
        when(recetas.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.detalle(99L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    @Test
    void publicarRecetaMedianteApi() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("autor@correo.cl");

        Receta creada = recetaEjemplo();

        when(servicio.publicar(
                "autor@correo.cl",
                "Completo italiano",
                "Pan y palta",
                "Preparar",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "https://ejemplo.cl/foto.jpg",
                "https://ejemplo.cl/video"))
                .thenReturn(creada);

        when(recetas.findById(7L))
                .thenReturn(Optional.of(creada));

        var datos = new RecetaApiController.NuevaRecetaRequest(
                "Completo italiano",
                "Pan y palta",
                "Preparar",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "https://ejemplo.cl/foto.jpg",
                "https://ejemplo.cl/video");

        var resultado = controlador.publicar(datos, jwt);

        assertEquals(7L, resultado.id());
        assertEquals("Completo italiano", resultado.nombre());

        verify(servicio).publicar(
                "autor@correo.cl",
                "Completo italiano",
                "Pan y palta",
                "Preparar",
                "Chilena",
                "Chile",
                15,
                "Baja",
                "https://ejemplo.cl/foto.jpg",
                "https://ejemplo.cl/video");
    }

    @Test
    void rechazarPublicacionConDatosInvalidos() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getSubject()).thenReturn("autor@correo.cl");

        var datos = new RecetaApiController.NuevaRecetaRequest(
                "", "Pan", "Preparar", "Chilena",
                "Chile", 15, "Baja", "", "");

        when(servicio.publicar(
                "autor@correo.cl", "",
                "Pan", "Preparar", "Chilena",
                "Chile", 15, "Baja", "", ""))
                .thenThrow(new IllegalArgumentException(
                        "Nombre obligatorio"));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> controlador.publicar(datos, jwt));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verify(recetas, never()).findById(anyLong());
    }
}
