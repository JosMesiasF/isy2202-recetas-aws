
package com.example.demo.controller;

import com.example.demo.model.Receta;
import com.example.demo.repository.RecetaRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class BusquedaControllerTest {

    private RecetaRepository recetas;
    private BusquedaController controlador;

    @BeforeEach
    void configurar() {
        recetas = mock(RecetaRepository.class);
        controlador = new BusquedaController(recetas);
    }

    private MockMvc crearMvc() {
        InternalResourceViewResolver resolver =
                new InternalResourceViewResolver();
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");

        return standaloneSetup(controlador)
                .setViewResolvers(resolver)
                .build();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Specification<Receta> capturarFiltros() {
        ArgumentCaptor<Specification> captor =
                ArgumentCaptor.forClass(Specification.class);

        verify(recetas).findAll(
                captor.capture(),
                eq(Sort.by("nombre").ascending()));

        return captor.getValue();
    }

    @Test
    void mostrarFormularioDeBusqueda() throws Exception {
        when(recetas.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of());

        crearMvc().perform(get("/recetas/buscar"))
                .andExpect(status().isOk())
                .andExpect(view().name("buscar"))
                .andExpect(model().attribute("nombre", ""))
                .andExpect(model().attribute("dificultad", ""));
    }

    @Test
    void mostrarResultadosDeBusqueda() throws Exception {
        Receta receta = new Receta();
        receta.setNombre("Completo italiano");

        when(recetas.findAll(
                any(Specification.class),
                any(Sort.class)))
                .thenReturn(List.of(receta));

        crearMvc().perform(
                get("/recetas/buscar")
                        .param("nombre", "Completo"))
                .andExpect(status().isOk())
                .andExpect(view().name("buscar"))
                .andExpect(model().attribute(
                        "resultados", List.of(receta)))
                .andExpect(model().attribute(
                        "nombre", "Completo"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void aplicarTodosLosFiltros() {
        ExtendedModelMap modelo = new ExtendedModelMap();

        controlador.buscar(
                "  Completo  ",
                "  Chilena  ",
                "  Palta  ",
                "  Chile  ",
                "  Media  ",
                modelo);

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
        verify(cb).equal(minusculas, "media");

        assertEquals("  Completo  ", modelo.get("nombre"));
        assertEquals("  Media  ", modelo.get("dificultad"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void permitirBusquedaSinFiltros() {
        ExtendedModelMap modelo = new ExtendedModelMap();

        String vista = controlador.buscar(
                "", "", "", "", "", modelo);

        assertEquals("buscar", vista);

        Specification<Receta> filtros = capturarFiltros();

        Root<Receta> root = mock(Root.class);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);

        assertDoesNotThrow(
                () -> filtros.toPredicate(root, query, cb));
    }
}
